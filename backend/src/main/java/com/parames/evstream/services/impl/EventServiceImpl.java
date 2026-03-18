package com.parames.evstream.services.impl;

import com.parames.evstream.domain.CreateEventRequest;
import com.parames.evstream.domain.UpdateEventRequest;
import com.parames.evstream.domain.UpdateTicketTypeRequest;
import com.parames.evstream.domain.entities.Event;
import com.parames.evstream.domain.entities.EventStatusEnum;
import com.parames.evstream.domain.entities.TicketType;
import com.parames.evstream.domain.entities.User;
import com.parames.evstream.exceptions.EventNotFoundException;
import com.parames.evstream.exceptions.EventUpdateException;
import com.parames.evstream.exceptions.TicketTypeNotFoundException;
import com.parames.evstream.exceptions.UserNotFoundException;
import com.parames.evstream.repositories.EventRepository;
import com.parames.evstream.repositories.UserRepository;
import com.parames.evstream.services.EventService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @Override
    @Transactional
    public Event createEvent(UUID organizerId, CreateEventRequest event) {

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("User with ID '%s' not found", organizerId)));

        Event eventToCreate = new Event();

        List<TicketType> ticketTypesToCreate = event.getTicketTypes()
                .stream()
                .map(ticketType -> {
                    TicketType ticketTypeToCreate = new TicketType();
                    ticketTypeToCreate.setName(ticketType.getName());
                    ticketTypeToCreate.setPrice(ticketType.getPrice());
                    ticketTypeToCreate.setDescription(ticketType.getDescription());
                    ticketTypeToCreate.setTotalAvailable(ticketType.getTotalAvailable());
                    ticketTypeToCreate.setEvent(eventToCreate);
                    return ticketTypeToCreate;
                })
                .toList();

        eventToCreate.setName(event.getName());
        eventToCreate.setStart(event.getStart());
        eventToCreate.setEnd(event.getEnd());
        eventToCreate.setVenue(event.getVenue());
        eventToCreate.setSalesStart(event.getSalesStart());
        eventToCreate.setSalesEnd(event.getSalesEnd());
        eventToCreate.setStatus(event.getStatus());
        eventToCreate.setOrganizer(organizer);
        eventToCreate.setTicketTypes(ticketTypesToCreate);

        return eventRepository.save(eventToCreate);
    }

    // ================================
    // ORGANIZER EVENTS
    // ================================

    @Override
    public Page<Event> listEventsForOrganizer(UUID organizerId, Pageable pageable) {
        return eventRepository.findByOrganizerId(organizerId, pageable);
    }

    @Override
    public Optional<Event> getEventForOrganizer(UUID organizerId, UUID id) {
        return eventRepository.findByIdAndOrganizerId(id, organizerId);
    }

    @Override
    @Transactional
    public Event updateEventForOrganizer(UUID organizerId, UUID id, UpdateEventRequest event) {

        if (event.getId() == null) {
            throw new EventUpdateException("Event ID cannot be null");
        }

        if (!id.equals(event.getId())) {
            throw new EventUpdateException("Cannot update the ID of an event");
        }

        Event existingEvent = eventRepository
                .findByIdAndOrganizerId(id, organizerId)
                .orElseThrow(() -> new EventNotFoundException(
                        String.format("Event with ID '%s' does not exist", id)));

        existingEvent.setName(event.getName());
        existingEvent.setStart(event.getStart());
        existingEvent.setEnd(event.getEnd());
        existingEvent.setVenue(event.getVenue());
        existingEvent.setSalesStart(event.getSalesStart());
        existingEvent.setSalesEnd(event.getSalesEnd());
        existingEvent.setStatus(event.getStatus());

        // Handle Ticket Types

        Set<UUID> requestTicketTypeIds = event.getTicketTypes()
                .stream()
                .map(UpdateTicketTypeRequest::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        existingEvent.getTicketTypes().removeIf(existingTicketType ->
                !requestTicketTypeIds.contains(existingTicketType.getId()));

        Map<UUID, TicketType> existingTicketTypesIndex =
                existingEvent.getTicketTypes()
                        .stream()
                        .collect(Collectors.toMap(TicketType::getId, Function.identity()));

        for (UpdateTicketTypeRequest ticketType : event.getTicketTypes()) {

            if (ticketType.getId() == null) {

                TicketType newTicketType = new TicketType();
                newTicketType.setName(ticketType.getName());
                newTicketType.setPrice(ticketType.getPrice());
                newTicketType.setDescription(ticketType.getDescription());
                newTicketType.setTotalAvailable(ticketType.getTotalAvailable());
                newTicketType.setEvent(existingEvent);

                existingEvent.getTicketTypes().add(newTicketType);

            } else if (existingTicketTypesIndex.containsKey(ticketType.getId())) {

                TicketType existingTicketType =
                        existingTicketTypesIndex.get(ticketType.getId());

                existingTicketType.setName(ticketType.getName());
                existingTicketType.setPrice(ticketType.getPrice());
                existingTicketType.setDescription(ticketType.getDescription());
                existingTicketType.setTotalAvailable(ticketType.getTotalAvailable());

            } else {
                throw new TicketTypeNotFoundException(
                        String.format("Ticket type with ID '%s' does not exist",
                                ticketType.getId()));
            }
        }

        return eventRepository.save(existingEvent);
    }

    @Override
    @Transactional
    public void deleteEventForOrganizer(UUID organizerId, UUID id) {
        getEventForOrganizer(organizerId, id)
                .ifPresent(eventRepository::delete);
    }

    // ================================
    // PUBLIC EVENTS (Redis Toggle Simulation)
    // ================================

    @Override
    public Page<Event> listPublishedEvents(Pageable pageable) {

        long start = System.currentTimeMillis();



        Page<Event> result =
                eventRepository.findByStatus(EventStatusEnum.PUBLISHED, pageable);

        long end = System.currentTimeMillis();
        System.out.println("List Response Time → " + (end - start) + " ms");

        return result;
    }

    @Override
    public Page<Event> searchPublishedEvents(String query, Pageable pageable) {

        long start = System.currentTimeMillis();


        Page<Event> result =
                eventRepository.findByStatusAndNameContainingIgnoreCase(
                        EventStatusEnum.PUBLISHED,
                        query,
                        pageable
                );

        long end = System.currentTimeMillis();
        System.out.println("Search Response Time → " + (end - start) + " ms");

        return result;
    }

    @Override
    public Optional<Event> getPublishedEvent(UUID id) {
        return eventRepository.findByIdAndStatus(id, EventStatusEnum.PUBLISHED);
    }
}