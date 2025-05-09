
package com.backend.tl1system_fwf_logistics_spring.app.cargo.service;

import com.backend.tl1system_fwf_logistics_spring.app.cargo.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.repository.CargoDao;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.repository.CargoRepository;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.service.CargoContainerService;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRoute;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.service.CargoRouteService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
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
    public Map<String, Object> getDetailByCargoId(Headers headers, UUID cargoId) {
        return cargoDao.getDetailByCargoId(headers, cargoId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, Cargo cargo) {

        List<CargoContainer> cargoContainers = new ArrayList<>(cargo.getCargoContainers());
        List<CargoRoute> cargoRoutes = new ArrayList<>(cargo.getCargoRoutes());

        cargoRepository.save(cargo);

        // CARGO CONTAINER
        for (CargoContainer cargoContainer : cargoContainers) {
            cargoContainer.setCargo(cargo);
        }
        cargoContainerService.saveAll(headers, cargoContainers, new ArrayList<>());

        // ROUTE
        for (CargoRoute cargoRoute : cargoRoutes) {
            cargoRoute.setCargo(cargo);
        }
        cargoRouteService.saveAll(headers, cargoRoutes, new ArrayList<>());

        return cargo.getCargoId();

    }

}

