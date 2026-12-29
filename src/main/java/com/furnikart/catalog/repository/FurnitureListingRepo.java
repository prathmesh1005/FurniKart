package com.furnikart.catalog.repository;

import com.furnikart.catalog.entity.FurnitureListing;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FurnitureListingRepo extends JpaRepository<FurnitureListing,Long>
{

}
