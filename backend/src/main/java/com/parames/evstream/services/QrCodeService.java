package com.parames.evstream.services;

import com.parames.evstream.domain.entities.QrCode;
import com.parames.evstream.domain.entities.Ticket;
import java.util.UUID;

public interface QrCodeService {

  QrCode generateQrCode(Ticket ticket);

  byte[] getQrCodeImageForUserAndTicket(UUID userId, UUID ticketId);
}
