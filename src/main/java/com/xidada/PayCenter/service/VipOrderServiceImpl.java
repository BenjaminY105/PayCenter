package com.xidada.PayCenter.service;


import com.xidada.PayCenter.intf.entity.VipOrder;
import com.xidada.PayCenter.intf.mapper.VipOrderMapper;
import com.xidada.PayCenter.intf.service.VipOrderService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class VipOrderServiceImpl implements VipOrderService {

    @Resource
    private VipOrderMapper vipOrderMapper;


    @Override
    public VipOrder loadById(int id) {
        return vipOrderMapper.loadById(id);
    }

    @Override
    public int insert(VipOrder order) {
        return vipOrderMapper.insert(order);
    }

    @Override
    public int update(VipOrder order) {

        return vipOrderMapper.update(order);
    }



}
