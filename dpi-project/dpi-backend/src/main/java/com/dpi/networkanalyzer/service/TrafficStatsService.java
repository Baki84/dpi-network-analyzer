package com.dpi.networkanalyzer.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TrafficStatsService {

    // AtomicInteger is thread-safe counter
    // "Atomic" means multiple threads can increment it
    // at the same time without corrupting the value
    // This is important because packets arrive on a background thread
    private final AtomicInteger packetCountThisSecond = new AtomicInteger(0);

    // Stores last 60 seconds of packet rates
    // e.g. [5, 12, 8, 23, 15, ...] = packets per second history
    private final List<Integer> history =
            Collections.synchronizedList(new ArrayList<>());

    // ── Called by PacketService every time a packet is saved ──────────────
    // Increments the counter for the current second
    public void increment() {
        packetCountThisSecond.incrementAndGet();
    }

    // ── Called every second by the WebSocket broadcaster ──────────────────
    // Reads current count, resets it to 0, adds to history
    // Returns the count so broadcaster can send it to frontend
    public int flushAndGetRate() {

        // getAndSet(0) = read current value AND reset to 0 atomically
        // This ensures we don't lose any counts between read and reset
        int count = packetCountThisSecond.getAndSet(0);

        // Add to history
        history.add(count);

        // Keep only last 60 seconds
        // If history grows beyond 60, remove the oldest entry
        if (history.size() > 60) {
            history.remove(0);
        }

        return count;
    }

    // ── Returns full 60-second history ────────────────────────────────────
    // Used when a new client connects — send them the full history
    // so their chart isn't empty
    public List<Integer> getHistory() {
        return new ArrayList<>(history);
    }

    // ── Returns current live rate (without resetting) ─────────────────────
    public int getCurrentRate() {
        return packetCountThisSecond.get();
    }
}