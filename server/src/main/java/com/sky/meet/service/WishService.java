package com.sky.meet.service;

import com.sky.meet.dto.wish.WishCompleteDTO;
import com.sky.meet.dto.wish.WishSaveDTO;
import com.sky.meet.vo.wish.WishVO;

import java.util.List;

public interface WishService {
    WishVO create(Long coupleId, Long userId, WishSaveDTO dto);
    WishVO update(Long coupleId, WishSaveDTO dto);
    void delete(Long coupleId, Long wishId);
    WishVO complete(Long coupleId, Long wishId, WishCompleteDTO dto);
    List<WishVO> listByCouple(Long coupleId, Integer statusFilter);
    WishVO getById(Long coupleId, Long wishId);
}
