package com.oussama.bench;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import com.oussama.hotel.grpc.generated.HotelServiceGrpc;
import com.oussama.hotel.grpc.generated.ReservationReply;
import com.oussama.hotel.grpc.generated.ReservationRequest;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

/**
 * Load generator for the gRPC variant: fixed concurrency for a fixed duration,
 * then prints throughput and p50/p95/p99 like k6 does for the other protocols.
 */
public final class GrpcBench {

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 9090;
        int concurrency = args.length > 2 ? Integer.parseInt(args[2]) : 50;
        int seconds = args.length > 3 ? Integer.parseInt(args[3]) : 60;

        // usePlaintext + explicit InetSocketAddress: the default "unix:" resolver is
// rejected by the shaded Netty transport on Windows
        ManagedChannel channel = io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder
                .forAddress(new java.net.InetSocketAddress(host, port))
                .usePlaintext()
                .build();
        HotelServiceGrpc.HotelServiceBlockingStub stub = HotelServiceGrpc.newBlockingStub(channel);

        // warmup so the JIT and the channel are ready before measuring
        for (int i = 0; i < 100; i++) {
            stub.getReservation(ReservationRequest.newBuilder().setId(1).build());
        }

        AtomicLong errors = new AtomicLong();
        List<Long> latencies = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(concurrency);
        ExecutorService pool = Executors.newFixedThreadPool(concurrency);
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(seconds);

        for (int i = 0; i < concurrency; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    while (System.nanoTime() < deadline) {
                        long id = 1 + (long) (Math.random() * 20);
                        long t0 = System.nanoTime();
                        ReservationReply reply = stub.getReservation(
                                ReservationRequest.newBuilder().setId(id).build());
                        long elapsed = System.nanoTime() - t0;
                        if (reply.getId() <= 0) {
                            errors.incrementAndGet();
                        } else {
                            latencies.add(elapsed);
                        }
                    }
                } catch (Exception e) {
                    errors.incrementAndGet();
                } finally {
                    done.countDown();
                }
            });
        }

        long wallStart = System.nanoTime();
        start.countDown();
        done.await();
        long wallNanos = System.nanoTime() - wallStart;
        pool.shutdown();
        channel.shutdownNow();

        List<Long> sorted = new ArrayList<>(latencies);
        Collections.sort(sorted);
        double rps = sorted.size() / (wallNanos / 1_000_000_000.0);

        System.out.println("gRPC results");
        System.out.printf("  requests : %d%n", sorted.size());
        System.out.printf("  errors   : %d (%.2f%%)%n", errors.get(),
                100.0 * errors.get() / Math.max(1, sorted.size() + errors.get()));
        System.out.printf("  rps      : %.0f%n", rps);
        System.out.printf("  avg      : %.2f ms%n", ms(sorted, 0.50));
        System.out.printf("  p50      : %.2f ms%n", percentile(sorted, 0.50));
        System.out.printf("  p95      : %.2f ms%n", percentile(sorted, 0.95));
        System.out.printf("  p99      : %.2f ms%n", percentile(sorted, 0.99));
    }

    private static double ms(List<Long> sorted, double ratio) {
        double sum = 0;
        for (long v : sorted) {
            sum += v;
        }
        return sum / Math.max(1, sorted.size()) / 1_000_000.0;
    }

    private static double percentile(List<Long> sorted, double p) {
        if (sorted.isEmpty()) {
            return 0;
        }
        int index = (int) Math.ceil(p * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(sorted.size() - 1, index))) / 1_000_000.0;
    }

    private GrpcBench() {
    }
}