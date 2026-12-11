package com.moviebooking.notification.event;

/** Spring application event: an e-mail was queued and should be "sent" asynchronously. */
public record EmailRequestedEvent(Long notificationId) {}
