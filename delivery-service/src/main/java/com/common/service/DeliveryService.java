package com.common.service;

import com.common.dto.DeliveryAssignmentDTO;
import com.common.model.DeliveryStatus;

public interface DeliveryService {

	DeliveryAssignmentDTO assignDeliveryToPatner(Integer orderId);
	
	DeliveryAssignmentDTO updateDeliveryStatus(Integer orderId,DeliveryStatus status);
}
