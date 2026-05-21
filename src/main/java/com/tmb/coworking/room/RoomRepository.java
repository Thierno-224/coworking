package com.tmb.coworking.room;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RoomRepository extends
        JpaRepository<RoomEntity, Long >,
        JpaSpecificationExecutor<RoomEntity> {

    Page<RoomEntity> findByName(String name, Pageable pageable);
}
