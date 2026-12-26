package com.furnikart.catalog.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.furnikart.user.entity.Login;

@Entity
@Table(name = "listing_offers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long offerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "listing_id", nullable = false)
    private FurnitureListing listing;

    @ManyToOne(fetch = FetchType.LAZY) //call on need
    @JoinColumn(name = "buyer_id", nullable = false)
    private Login buyer;

   // double is a fast, fixed-precision binary floating-point type. It is suitable when small rounding errors
   // are acceptable. BigDecimal represents decimal values with arbitrary precision
    @Column(nullable = false, precision = 10, scale = 2) //
    private BigDecimal offeredPrice; //

    @Enumerated(EnumType.STRING)  // db store ORDINAL value using string we can safely change order of enum
    @Column(nullable = false)
    private OfferStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist //   Right before the initial
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (status == null) {
            status = OfferStatus.PENDING;
        }
    }

    @PreUpdate   //Right before an UPDATE when dirty state is detected.
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}