
package com.backend.tl1system_fwf_logistics_spring.app.shipment.service;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentDao;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentDao shipmentDao;
    private final ShipmentRepository shipmentRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? shipmentDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> shipment = shipmentDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : shipment.size()), shipment);
    }

    @Override
    public Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, List<ColumnUtil> columnData){

        // Match Data & Columns
        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("columnData", columnData);
        exportData.put("rowData", rowData);

        return exportData;
    }

    @Override
    public Map<String, Object> getDetailByShipmentId(Headers headers, UUID shipmentId) {
        return shipmentDao.getDetailByShipmentId(headers, shipmentId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, Shipment shipment) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<Shipment> shipments, List<UUID> deletedShipmentIds) {

        if (deletedShipmentIds != null && !deletedShipmentIds.isEmpty()) {
            shipmentRepository.deleteByShipmentIds(deletedShipmentIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!shipments.isEmpty()){

            for (Shipment shipment : shipments){

                Shipment data = null;

                if (shipment.getShipmentId() == null){

                    data = new Shipment();
                    data.setShipmentTrackingNumber(shipment.getShipmentTrackingNumber());
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = shipmentRepository.findByShipmentId(shipment.getShipmentId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new Shipment();
                        data.setShipmentTrackingNumber(shipment.getShipmentTrackingNumber());
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setCargoContainer(shipment.getCargoContainer());
                data.setCommodity(shipment.getCommodity());
                data.setCommodityRemark(shipment.getCommodityRemark());
                data.setHsCode(shipment.getHsCode());
                data.setPackageAmount(shipment.getPackageAmount());
                data.setUom(shipment.getUom());
                data.setPieceAmount(shipment.getPieceAmount());
                data.setDimensionLength(shipment.getDimensionLength());
                data.setDimensionWidth(shipment.getDimensionWidth());
                data.setDimensionHeight(shipment.getDimensionHeight());
                data.setDimensionVolume(shipment.getDimensionVolume());
                data.setVolumeCbm(shipment.getVolumeCbm());
                data.setWeightValue(shipment.getWeightValue());
                data.setCbmValue(shipment.getCbmValue());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                shipmentRepository.save(data);
            }
        }
    }
}

