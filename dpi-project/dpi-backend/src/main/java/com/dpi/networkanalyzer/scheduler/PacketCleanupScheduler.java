package com.dpi.networkanalyzer.scheduler;

import com.dpi.networkanalyzer.service.PacketService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PacketCleanupScheduler
{
    private final PacketService packetService;

    public PacketCleanupScheduler(PacketService packetService)
    {
        this.packetService = packetService;
    }

    //Runs every Day at 2 AM

    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanPackets()
    {
        System.out.println("Running packets cleanup.....");

        packetService.deleteOldPackets(7);

        System.out.println("Packets cleanup completed. ");
    }
}
