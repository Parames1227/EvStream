package com.parames.evstream.mappers;

import com.parames.evstream.domain.CreateEventRequest;
import com.parames.evstream.domain.CreateTicketTypeRequest;
import com.parames.evstream.domain.UpdateEventRequest;
import com.parames.evstream.domain.UpdateTicketTypeRequest;
import com.parames.evstream.domain.dtos.CreateEventRequestDto;
import com.parames.evstream.domain.dtos.CreateEventResponseDto;
import com.parames.evstream.domain.dtos.CreateTicketTypeRequestDto;
import com.parames.evstream.domain.dtos.GetEventDetailsResponseDto;
import com.parames.evstream.domain.dtos.GetEventDetailsTicketTypesResponseDto;
import com.parames.evstream.domain.dtos.GetPublishedEventDetailsResponseDto;
import com.parames.evstream.domain.dtos.GetPublishedEventDetailsTicketTypesResponseDto;
import com.parames.evstream.domain.dtos.ListEventResponseDto;
import com.parames.evstream.domain.dtos.ListEventTicketTypeResponseDto;
import com.parames.evstream.domain.dtos.ListPublishedEventResponseDto;
import com.parames.evstream.domain.dtos.UpdateEventRequestDto;
import com.parames.evstream.domain.dtos.UpdateEventResponseDto;
import com.parames.evstream.domain.dtos.UpdateTicketTypeRequestDto;
import com.parames.evstream.domain.dtos.UpdateTicketTypeResponseDto;
import com.parames.evstream.domain.entities.Event;
import com.parames.evstream.domain.entities.TicketType;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {

  CreateTicketTypeRequest fromDto(CreateTicketTypeRequestDto dto);

  CreateEventRequest fromDto(CreateEventRequestDto dto);

  CreateEventResponseDto toDto(Event event);

  ListEventTicketTypeResponseDto toDto(TicketType ticketType);

  ListEventResponseDto toListEventResponseDto(Event event);

  GetEventDetailsTicketTypesResponseDto toGetEventDetailsTicketTypesResponseDto(
      TicketType ticketType);

  GetEventDetailsResponseDto toGetEventDetailsResponseDto(Event event);

  UpdateTicketTypeRequest fromDto(UpdateTicketTypeRequestDto dto);

  UpdateEventRequest fromDto(UpdateEventRequestDto dto);

  UpdateTicketTypeResponseDto toUpdateTicketTypeResponseDto(TicketType ticketType);

  UpdateEventResponseDto toUpdateEventResponseDto(Event event);

  ListPublishedEventResponseDto toListPublishedEventResponseDto(Event event);

  GetPublishedEventDetailsTicketTypesResponseDto toGetPublishedEventDetailsTicketTypesResponseDto(
      TicketType ticketType);

  GetPublishedEventDetailsResponseDto toGetPublishedEventDetailsResponseDto(Event event);
}
