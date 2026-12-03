package com.example.pubsub.listener;

import com.example.pubsub.event.UserRegisteredEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    @Async
    @EventListener
    public void onUserRegistered(UserRegisteredEvent e) {
        System.out.println("[" + Thread.currentThread().getName() + "] Sending Welcome Email to "
                + e.name() + " (" + e.email() + ")");
    }
}