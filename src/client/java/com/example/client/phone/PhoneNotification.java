package com.example.client.phone;

/** One notification. Never log these: they hold private content. */
public record PhoneNotification(String app, String title, String body) {
}
