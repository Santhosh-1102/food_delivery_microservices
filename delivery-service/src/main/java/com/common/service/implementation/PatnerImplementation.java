package com.common.service.implementation;

import org.springframework.stereotype.Service;

import com.common.dto.PatnerDTO;
import com.common.model.DeliveryPatner;
import com.common.repository.DeliveryPatnerRepo;
import com.common.service.PatnerService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatnerImplementation implements PatnerService{

	private final DeliveryPatnerRepo deliveryPatnerRepo;
	
	@Override
	public PatnerDTO createPatner(PatnerDTO patnerDTO) {
		DeliveryPatner patner = deliveryPatnerRepo.save(makeDeliveryPatner(patnerDTO));
		return makeDeliveryPatnerDTO(patner);
	}
	
	private DeliveryPatner makeDeliveryPatner(PatnerDTO dto) {
		return new DeliveryPatner(
				dto.getPatnerId(),
				dto.getPatrnerName(),
				dto.getPatnerPhone(),
				dto.getAvailable() != null ? dto.getAvailable() : true
				);
	}
	private PatnerDTO  makeDeliveryPatnerDTO(DeliveryPatner patner) {
		return new PatnerDTO(
				patner.getPatnerId(),
				patner.getPatrnerName(),
				patner.getPatnerPhone(),
				patner.getAvailable()
				);
	}

}
