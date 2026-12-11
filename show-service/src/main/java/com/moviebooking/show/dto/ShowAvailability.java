package com.moviebooking.show.dto;

/** One distinct (date, language, format) combination that still has at least one upcoming show. */
public record ShowAvailability(String date, String language, String format) {}
