
package com.backend.tl1system_fwf_logistics_spring.app.cargo.service;

import com.backend.tl1system_fwf_logistics_spring.app.cargo.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.repository.CargoDao;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.repository.CargoRepository;
import com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.model.CargoCheckPoint;
import com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.repository.CargoCheckPointRepository;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.repository.CargoContainerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.service.CargoContainerService;
import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.model.CargoInvoiceStatement;
import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.repository.CargoInvoiceStatementRepository;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRoute;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.service.CargoRouteService;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.model.CheckPoint;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.repository.CheckPointRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CargoServiceImpl implements CargoService {

    private final CargoDao cargoDao;
    private final CargoRepository cargoRepository;
    private final CargoContainerService cargoContainerService;
    private final CargoRouteService cargoRouteService;
    private final CheckPointRepository checkPointRepository;
    private final CargoCheckPointRepository cargoCheckPointRepository;
    private final CargoContainerRepository cargoContainerRepository;
    private final CargoInvoiceStatementRepository cargoInvoiceStatementRepository;
    private final AppUtil appUtil;
    private final ShipmentRepository shipmentRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? cargoDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> cargo = cargoDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : cargo.size()), cargo);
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
    public List<Map<String, Object>> getCustomerBillList(Headers headers, Map<String, Object> filter) {
        return cargoDao.getCustomerBillList(headers, filter);
    }

    @Override
    public Map<String, Object> getDetailByCargoId(Headers headers, UUID cargoId) {
        return cargoDao.getDetailByCargoId(headers, cargoId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, Cargo cargo) {

        boolean isNew = cargo.getCargoId() == null;

        List<CargoContainer> cargoContainers = new ArrayList<>(cargo.getCargoContainers());
        List<CargoRoute> cargoRoutes = new ArrayList<>(cargo.getCargoRoutes());

        cargoRepository.save(cargo);

        // CARGO CONTAINER
        for (CargoContainer cargoContainer : cargoContainers) {
            cargoContainer.setCargo(cargo);
        }
        cargoContainerService.saveAll(headers, cargoContainers, cargo.getDeletedCargoContainerIds());

        // ROUTE
        for (CargoRoute cargoRoute : cargoRoutes) {
            cargoRoute.setCargo(cargo);
        }
        cargoRouteService.saveAll(headers, cargoRoutes, cargo.getDeletedCargoRouteIds());


        // CHECK POINT
        // Create Booking
        CheckPoint checkPoint = checkPointRepository.findByCheckPointCode("2025001");

        if (checkPoint != null && isNew) {

            CargoCheckPoint cargoCheckPoint = new CargoCheckPoint();
            cargoCheckPoint.setCargo(cargo);
            cargoCheckPoint.setCheckPoint(checkPoint);
            cargoCheckPoint.setBranch(headers.getCurrentBranch());
            cargoCheckPoint.setCountry(headers.getCurrentBranch().getCountry());
            cargoCheckPoint.setProvince(headers.getCurrentBranch().getProvince());
            cargoCheckPoint.setDistrict(headers.getCurrentBranch().getDistrict());
            cargoCheckPoint.setCommune(headers.getCurrentBranch().getCommune());
            cargoCheckPoint.setVillage(headers.getCurrentBranch().getVillage());

            cargoCheckPoint.setContactPerson(headers.getOperatedBy().getFullName());
            cargoCheckPoint.setContactPhone(headers.getOperatedBy().getContactPhone());
            cargoCheckPoint.setCheckPointBy(headers.getOperatedBy());
            cargoCheckPoint.setCheckPointAt(headers.getOperatedAt());

            cargoCheckPoint.setActiveAt(headers.getOperatedAt());
            cargoCheckPoint.setExpireAt(null);
            cargoCheckPoint.setOperationStatus(1);
            cargoCheckPoint.setVisibleStatus(1);
            cargoCheckPoint.setEnableStatus(1);
            cargoCheckPoint.setDeletedStatus(0);

            cargoCheckPoint.setCreatedBy(headers.getOperatedBy());
            cargoCheckPoint.setCreatedAt(headers.getOperatedAt());

            cargoCheckPointRepository.save(cargoCheckPoint);

            // UPDATE LAST CHECK POINT TO CARGO
            Cargo cargoData = cargoRepository.findByCargoId(cargo.getCargoId());
            cargoData.setLastCargoCheckPoint(cargoCheckPoint);
            cargoRepository.save(cargoData);
        }

        // RE-UPDATE TOTAL AMOUNT
        if (!isNew) {

            int cargoTotalPackageAmount = 0;
            int cargoTotalPieceAmount = 0;
            double cargoTotalWeight = 0;
            double cargoTotalCbm = 0;

            cargoContainers = new ArrayList<>(cargoContainerRepository.findByCargoId(cargo.getCargoId()));

            for (CargoContainer cargoContainer : cargoContainers){

                int totalPackageAmount = 0;
                int totalPieceAmount = 0;
                double totalWeightValue = 0;
                double totalCbmValue = 0;

                CargoContainer cargoContainerData = cargoContainerRepository.findByCargoContainerId(cargoContainer.getCargoContainerId());

                List<Shipment> shipments = shipmentRepository.findByCargoContainerId(cargoContainer.getCargoContainerId());
                for (Shipment shipment : shipments) {

                    totalPackageAmount += shipment.getPackageAmount() != null ? shipment.getPackageAmount() : 0;
                    totalPieceAmount += shipment.getPieceAmount() != null ? shipment.getPieceAmount() : 0;

                    totalWeightValue += shipment.getWeightValue() != null ? appUtil.roundNumber(shipment.getWeightValue(), 3) : 0;
                    totalCbmValue += shipment.getCbmValue() != null ? appUtil.roundNumber(shipment.getCbmValue(), 3) : 0;
                }

                cargoContainerData.setTotalPackageAmount(totalPackageAmount);
                cargoContainerData.setTotalPieceAmount(totalPieceAmount);
                cargoContainerData.setTotalWeight(appUtil.roundNumber(totalWeightValue, 3));
                cargoContainerData.setTotalCbm(appUtil.roundNumber(totalCbmValue, 3));

                cargoContainerRepository.save(cargoContainerData);

                cargoTotalPackageAmount += totalPackageAmount;
                cargoTotalPieceAmount += totalPieceAmount;
                cargoTotalWeight += totalWeightValue;
                cargoTotalCbm += totalCbmValue;

            }

            Cargo cargoData = cargoRepository.findByCargoId(cargo.getCargoId());

            cargoData.setTotalPackageAmount(cargoTotalPackageAmount);
            cargoData.setTotalPieceAmount(cargoTotalPieceAmount);
            cargoData.setTotalWeight(appUtil.roundNumber(cargoTotalWeight, 3));
            cargoData.setTotalCbm(appUtil.roundNumber(cargoTotalCbm, 3));

            cargoRepository.save(cargoData);

        }

        return cargo.getCargoId();

    }

    @Override
    @Transactional
    public UUID saveInvoiceStatement(Headers headers, Cargo cargo) {

        List<CargoInvoiceStatement> cargoInvoiceStatements = new ArrayList<>(cargo.getCargoInvoiceStatements());

        cargoInvoiceStatementRepository.saveAll(cargoInvoiceStatements);

        return cargo.getCargoId();
    }
}

