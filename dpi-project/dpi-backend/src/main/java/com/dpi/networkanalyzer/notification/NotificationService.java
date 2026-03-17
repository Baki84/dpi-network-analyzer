package com.dpi.networkanalyzer.notification;

import org.springframework.stereotype.Service;


@Service
public class NotificationService
{
    public void sendAlert(String message){
        if(message != null){
            System.out.println("ALERT : " + message);
        }
    }
}