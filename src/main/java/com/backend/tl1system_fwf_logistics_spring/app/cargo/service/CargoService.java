package com.backend.tl1system_fwf_logistics_spring.app.cargo.service;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.model.Cargo;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CargoService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);
     List<Map<String, Object>> getCustomerBillList(Headers headers, Map<String, Object> filter);

     UUID save(Headers headers, Cargo cargo);

     UUID saveInvoiceStatement(Headers headers, Cargo cargo);

     Map<String, Object> getDetailByCargoId(Headers headers, UUID cargoId);
}
