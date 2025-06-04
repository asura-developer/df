
package com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.service;

import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.repository.CargoRouteDao;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.repository.CargoRouteRepository;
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
public class CargoRouteServiceImpl implements CargoRouteService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CargoRouteDao cargoRouteDao;
    private final CargoRouteRepository cargoRouteRepository;
    private final CargoRouteMapStruct cargoRouteMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? cargoRouteDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> cargoRoute = cargoRouteDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : cargoRoute.size()), cargoRoute);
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
    public Map<String, Object> getDetailByCargoRouteId(Headers headers, UUID cargoRouteId) {
        return cargoRouteDao.getDetailByCargoRouteId(headers, cargoRouteId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CargoRoute cargoRoute) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<CargoRoute> cargoRoutes, List<UUID> deletedCargoRouteIds) {

        if (deletedCargoRouteIds != null && !deletedCargoRouteIds.isEmpty()) {
            cargoRouteRepository.deleteByCargoRouteIds(deletedCargoRouteIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!cargoRoutes.isEmpty()){

            int orderLevel = 1;
            for (CargoRoute cargoRoute : cargoRoutes){

                CargoRoute data = null;

                if (cargoRoute.getCargoRouteId() == null){

                    data = new CargoRoute();
                    data.setCargoRouteTrackingNumber(cargoRoute.getCargoRouteTrackingNumber());
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = cargoRouteRepository.findByCargoRouteId(cargoRoute.getCargoRouteId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new CargoRoute();
                        data.setCargoRouteTrackingNumber(cargoRoute.getCargoRouteTrackingNumber());
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setCargo(cargoRoute.getCargo());
                data.setMblNumber(cargoRoute.getMblNumber());
                data.setHblNumber(cargoRoute.getHblNumber());
                data.setAgent(cargoRoute.getAgent());

                data.setOriginCountry(cargoRoute.getOriginCountry());
                data.setOriginProvince(cargoRoute.getOriginProvince());
                data.setOriginDistrict(cargoRoute.getOriginDistrict());
                data.setOriginCommune(cargoRoute.getOriginCommune());
                data.setOriginVillage(cargoRoute.getOriginVillage());

                data.setDestinationCountry(cargoRoute.getDestinationCountry());
                data.setDestinationProvince(cargoRoute.getDestinationProvince());
                data.setDestinationDistrict(cargoRoute.getDestinationDistrict());
                data.setDestinationCommune(cargoRoute.getDestinationCommune());
                data.setDestinationVillage(cargoRoute.getDestinationVillage());

                data.setCarrierName(cargoRoute.getCarrierName());
                data.setVesselName(cargoRoute.getVesselName());
                data.setVoyageNumber(cargoRoute.getVoyageNumber());

                data.setShippingMethod(cargoRoute.getShippingMethod());

                data.setEtdAt(appUtil.localDateTimeToUTC(headers.getTimezone(), cargoRoute.getEtdAt()));
                data.setEtaAt(appUtil.localDateTimeToUTC(headers.getTimezone(), cargoRoute.getEtaAt()));

                data.setOrderLevel(orderLevel);

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                cargoRouteRepository.save(data);

                orderLevel++;

            }
        }
    }
}

