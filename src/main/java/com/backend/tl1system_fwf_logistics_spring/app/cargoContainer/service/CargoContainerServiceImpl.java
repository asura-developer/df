
package com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.service;

import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.repository.CargoContainerDao;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.repository.CargoContainerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.service.ShipmentService;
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
public class CargoContainerServiceImpl implements CargoContainerService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CargoContainerDao cargoContainerDao;
    private final CargoContainerRepository cargoContainerRepository;
    private final CargoContainerMapStruct cargoContainerMapStruct;
    private final JdbcTemplate jdbcTemplate;
    private final ShipmentService shipmentService;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? cargoContainerDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> cargoContainer = cargoContainerDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : cargoContainer.size()), cargoContainer);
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
    public Map<String, Object> getDetailByCargoContainerId(Headers headers, UUID cargoContainerId) {
        return cargoContainerDao.getDetailByCargoContainerId(headers, cargoContainerId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CargoContainer cargoContainer) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<CargoContainer> cargoContainers, List<UUID> deletedCargoContainerIds) {

        if (!cargoContainers.isEmpty()){

            for (CargoContainer cargoContainer : cargoContainers){

                CargoContainer data = null;
                boolean isUpdateRecord = false;

                if (cargoContainer.getCargoContainerId() == null){

                    data = new CargoContainer();
                    data.setCargoContainerTrackingNumber(cargoContainer.getCargoContainerTrackingNumber());
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = cargoContainerRepository.findByCargoContainerId(cargoContainer.getCargoContainerId());

                    if (data != null) {

                        isUpdateRecord = true;
                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new CargoContainer();
                        data.setCargoContainerTrackingNumber(cargoContainer.getCargoContainerTrackingNumber());
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setCargo(cargoContainer.getCargo());
                data.setContainerNumber(cargoContainer.getContainerNumber());
                data.setContainerSize(cargoContainer.getContainerSize());
                data.setContainerSealNumber(cargoContainer.getContainerSealNumber());

                if (!isUpdateRecord) {
                    data.setTotalPackageAmount(cargoContainer.getTotalPackageAmount());
                    data.setUom(cargoContainer.getUom());
                    data.setTotalPieceAmount(cargoContainer.getTotalPieceAmount());
                    data.setTotalWeight(cargoContainer.getTotalWeight());
                    data.setTotalCbm(cargoContainer.getTotalCbm());
                }
                else {
                    data.setTotalPackageAmount(data.getTotalPackageAmount() + cargoContainer.getTotalPackageAmount());
                    data.setUom(cargoContainer.getUom());
                    data.setTotalPieceAmount(data.getTotalPieceAmount() + cargoContainer.getTotalPieceAmount());
                    data.setTotalWeight(data.getTotalWeight() + cargoContainer.getTotalWeight());
                    data.setTotalCbm(data.getTotalCbm() + cargoContainer.getTotalCbm());
                }

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                cargoContainerRepository.save(data);


                // SHIPMENT
                List<Shipment> shipments = cargoContainer.getShipments();
                for (Shipment shipment : shipments) {
                    shipment.setCargoContainer(data);
                }

                shipmentService.saveAll(headers, shipments, new ArrayList<>());
            }
        }
    }
}

