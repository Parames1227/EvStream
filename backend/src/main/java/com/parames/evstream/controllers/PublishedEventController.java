package com.parames.evstream.controllers;

import com.parames.evstream.domain.dtos.ListEventResponseDto;
import com.parames.evstream.domain.dtos.GetEventDetailsResponseDto;
import com.parames.evstream.domain.entities.Event;
import com.parames.evstream.mappers.EventMapper;
import com.parames.evstream.services.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/published-events")
@RequiredArgsConstructor
public class PublishedEventController {

    private final EventService eventService;
    private final EventMapper eventMapper;

    @GetMapping
    public ResponseEntity<Page<ListEventResponseDto>> listPublishedEvents(
            Pageable pageable
    ) {

        Page<Event> events = eventService.listPublishedEvents(pageable);

        return ResponseEntity.ok(
                events.map(eventMapper::toListEventResponseDto)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ListEventResponseDto>> searchPublishedEvents(
            @RequestParam String q,
            Pageable pageable
    ) {

        Page<Event> events =
                eventService.searchPublishedEvents(q, pageable);

        return ResponseEntity.ok(
                events.map(eventMapper::toListEventResponseDto)
        );
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<GetEventDetailsResponseDto> getPublishedEvent(
            @PathVariable UUID eventId
    ) {

        return eventService.getPublishedEvent(eventId)
                .map(eventMapper::toGetEventDetailsResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}