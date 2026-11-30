package com.common.service.implementation;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.common.dto.DeliveryAssignmentDTO;
import com.common.dto.OrderDTO;
import com.common.exception.DeliveryPatnerIsNotAvailableException;
import com.common.exception.InvalidDeliveryStatusException;
import com.common.exception.OrderAssignedAlreadyException;
import com.common.exception.OrderIdIsNotFoundException;
import com.common.model.DeliveryAssignment;
import com.common.model.DeliveryPatner;
import com.common.model.DeliveryStatus;
import com.common.repository.DeliveryAssignmentRepo;
import com.common.repository.DeliveryPatnerRepo;
import com.common.service.DeliveryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeliveryServiceImplementation implements DeliveryService {

    private final DeliveryAssignmentRepo assignmentRepo;
    private final DeliveryPatnerRepo patnerRepo;
    private final OrderClientService orderClientService;

    @Override
    @Transactional
    public DeliveryAssignmentDTO assignDeliveryToPatner(Integer orderId) {

        OrderDTO order = orderClientService.getOrder(orderId);
        if (order == null) {
            throw new OrderIdIsNotFoundException("Order id is not found: " + orderId);
        }

        if (assignmentRepo.existsByOrderId(orderId)) {
            throw new OrderAssignedAlreadyException("Order is assigned already: " + orderId);
        }

        DeliveryPatner deliveryPatner = patnerRepo
                .findFirstByAvailableTrue()
                .orElseThrow(() ->
                        new DeliveryPatnerIsNotAvailableException(
                                "All delivery partners are not available at this moment"
                        )
                );

        deliveryPatner.setAvailable(false);
        patnerRepo.save(deliveryPatner);

        DeliveryAssignment deliveryAssignment = new DeliveryAssignment();
        deliveryAssignment.setOrderId(orderId);
        deliveryAssignment.setPatnerId(deliveryPatner.getPatnerId());
        deliveryAssignment.setStatus(DeliveryStatus.ASSIGNED);
        deliveryAssignment.setAssignedAt(LocalDateTime.now());

        DeliveryAssignment deliveryAssigned = assignmentRepo.save(deliveryAssignment);

        return mapToDto(deliveryAssigned);
    }

    private DeliveryAssignmentDTO mapToDto(DeliveryAssignment assignment) {
        return new DeliveryAssignmentDTO(
                assignment.getAssignmentId(),
                assignment.getOrderId(),
                assignment.getPatnerId(),
                assignment.getStatus(),
                assignment.getAssignedAt()
        );
    }

    @Override
    @Transactional
    public DeliveryAssignmentDTO updateDeliveryStatus(Integer orderId, DeliveryStatus status) {

        DeliveryAssignment assignment = assignmentRepo.findByOrderId(orderId)
                .or(() -> assignmentRepo.findById(orderId))
                .orElseThrow(() -> new OrderIdIsNotFoundException("Delivery assignment not found for id: " + orderId));

        validateStatusTransition(assignment.getStatus(), status);
        assignment.setStatus(status);

        if (status == DeliveryStatus.DELIVERED) {
            DeliveryPatner patner = patnerRepo.findById(assignment.getPatnerId())
                    .orElseThrow(() ->
                            new DeliveryPatnerIsNotAvailableException("Delivery partner is not available")
                    );
            patner.setAvailable(true);
            patnerRepo.save(patner);
        }

        DeliveryAssignment deliveryAssignment = assignmentRepo.save(assignment);
        return mapToDto(deliveryAssignment);
    }

    private void validateStatusTransition(DeliveryStatus current, DeliveryStatus next) {
        if (current == DeliveryStatus.ASSIGNED && next == DeliveryStatus.PICKED_UP) return;
        if (current == DeliveryStatus.PICKED_UP && next == DeliveryStatus.DELIVERED) return;
        throw new InvalidDeliveryStatusException(
                "Invalid delivery status transition from " + current + " to " + next
        );
    }
}
