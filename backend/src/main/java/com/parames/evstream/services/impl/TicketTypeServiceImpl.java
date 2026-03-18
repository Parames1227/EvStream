package com.parames.evstream.services.impl;

import com.parames.evstream.domain.entities.Ticket;
import com.parames.evstream.domain.entities.TicketStatusEnum;
import com.parames.evstream.domain.entities.TicketType;
import com.parames.evstream.domain.entities.User;
import com.parames.evstream.exceptions.TicketTypeNotFoundException;
import com.parames.evstream.exceptions.TicketsSoldOutException;
import com.parames.evstream.exceptions.UserNotFoundException;
import com.parames.evstream.repositories.TicketRepository;
import com.parames.evstream.repositories.TicketTypeRepository;
import com.parames.evstream.repositories.UserRepository;
import com.parames.evstream.services.QrCodeService;
import com.parames.evstream.services.RedisLockService;
import com.parames.evstream.services.TicketTypeService;
import jakarta.transaction.Transactional;

import java.time.Duration;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TicketTypeServiceImpl implements TicketTypeService {

    private final UserRepository userRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final TicketRepository ticketRepository;
    private final QrCodeService qrCodeService;
    private final RedisLockService redisLockService;


    @Override
    @Transactional
    public Ticket purchaseTicket(UUID userId, UUID ticketTypeId) {

        String lockKey = "evstream:lock:ticket-type:" + ticketTypeId;
        String lockValue = userId.toString();

        boolean locked = redisLockService.tryLock(lockKey, lockValue, Duration.ofSeconds(10));

        if (!locked) {
            throw new RuntimeException("High traffic detected. Please try again in a moment.");
        }

        try {

            User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(
                    String.format("User with ID %s was not found", userId)
            ));

            TicketType ticketType = ticketTypeRepository.findByIdWithLock(ticketTypeId)
                    .orElseThrow(() -> new TicketTypeNotFoundException(
                            String.format("Ticket type with ID %s was not found", ticketTypeId)
                    ));

            int purchasedTickets = ticketRepository.countByTicketTypeId(ticketType.getId());
            Integer totalAvailable = ticketType.getTotalAvailable();

            if (purchasedTickets + 1 > totalAvailable) {
                throw new TicketsSoldOutException();
            }

            Ticket ticket = new Ticket();
            ticket.setStatus(TicketStatusEnum.PURCHASED);
            ticket.setTicketType(ticketType);
            ticket.setPurchaser(user);

            Ticket savedTicket = ticketRepository.save(ticket);

            qrCodeService.generateQrCode(savedTicket);

            return ticketRepository.save(savedTicket);

        } finally {
            redisLockService.unlock(lockKey, lockValue);
        }
    }
}