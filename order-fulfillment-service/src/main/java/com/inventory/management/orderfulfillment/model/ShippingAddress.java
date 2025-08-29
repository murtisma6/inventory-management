package com.inventory.management.orderfulfillment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Shipping Address Embeddable
 *
 * Represents a shipping address for order delivery.
 * Embedded within the Order entity.
 */
@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShippingAddress {

    @Size(max = 100, message = "Recipient name cannot exceed 100 characters")
    @Column(name = "recipient_name", length = 100)
    private String recipientName;

    @Size(max = 500, message = "Street address cannot exceed 500 characters")
    @Column(name = "street_address", length = 500)
    private String streetAddress;

    @Size(max = 100, message = "City cannot exceed 100 characters")
    @Column(name = "city", length = 100)
    private String city;

    @Size(max = 100, message = "State/Province cannot exceed 100 characters")
    @Column(name = "state", length = 100)
    private String state;

    @Size(max = 20, message = "Postal code cannot exceed 20 characters")
    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Size(max = 100, message = "Country cannot exceed 100 characters")
    @Column(name = "country", length = 100)
    private String country;

    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    @Column(name = "phone", length = 20)
    private String phone;

    @Size(max = 500, message = "Delivery instructions cannot exceed 500 characters")
    @Column(name = "delivery_instructions", length = 500)
    private String deliveryInstructions;

    /**
     * Get the full address as a formatted string
     */
    public String getFullAddress() {
        StringBuilder address = new StringBuilder();

        if (recipientName != null) {
            address.append(recipientName).append("\n");
        }

        if (streetAddress != null) {
            address.append(streetAddress).append("\n");
        }

        StringBuilder cityState = new StringBuilder();
        if (city != null) {
            cityState.append(city);
        }
        if (state != null) {
            if (cityState.length() > 0) cityState.append(", ");
            cityState.append(state);
        }
        if (postalCode != null) {
            if (cityState.length() > 0) cityState.append(" ");
            cityState.append(postalCode);
        }
        if (cityState.length() > 0) {
            address.append(cityState).append("\n");
        }

        if (country != null) {
            address.append(country);
        }

        return address.toString().trim();
    }

    /**
     * Check if the address is complete
     */
    public boolean isComplete() {
        return streetAddress != null && !streetAddress.trim().isEmpty() &&
               city != null && !city.trim().isEmpty() &&
               country != null && !country.trim().isEmpty();
    }

    /**
     * Get a short address summary
     */
    public String getAddressSummary() {
        StringBuilder summary = new StringBuilder();

        if (streetAddress != null) {
            summary.append(streetAddress);
        }

        if (city != null) {
            if (summary.length() > 0) summary.append(", ");
            summary.append(city);
        }

        if (state != null) {
            if (summary.length() > 0) summary.append(", ");
            summary.append(state);
        }

        return summary.toString();
    }

    /**
     * Validate address for shipping
     */
    public boolean isValidForShipping() {
        return isComplete() &&
               (phone != null && !phone.trim().isEmpty());
    }
}