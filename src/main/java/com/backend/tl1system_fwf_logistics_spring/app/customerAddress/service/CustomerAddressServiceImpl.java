
package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.service;

import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.repository.CustomerAddressDao;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.repository.CustomerAddressRepository;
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
public class CustomerAddressServiceImpl implements CustomerAddressService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CustomerAddressDao customerAddressDao;
    private final CustomerAddressRepository customerAddressRepository;
    private final CustomerAddressMapStruct customerAddressMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? customerAddressDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> customerAddress = customerAddressDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : customerAddress.size()), customerAddress);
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
    public Map<String, Object> getDetailByCustomerAddressId(Headers headers, UUID customerAddressId) {
        return customerAddressDao.getDetailByCustomerAddressId(headers, customerAddressId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CustomerAddress customerAddress) {


        return null;

    }

    @Override
    public void saveAll(Headers headers, List<CustomerAddress> customerAddresses, List<UUID> deletedCustomerAddressIds) {

        // DELETE RECORD
        if (deletedCustomerAddressIds != null && !deletedCustomerAddressIds.isEmpty()) {

            customerAddressRepository.deleteByCustomerAddressIds(deletedCustomerAddressIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!customerAddresses.isEmpty()) {

            for (CustomerAddress customerAddress: customerAddresses){

                CustomerAddress data = null;

                if (customerAddress.getCustomerAddressId() == null){

                    data = new CustomerAddress();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = customerAddressRepository.findByCustomerAddressId(customerAddress.getCustomerAddressId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new CustomerAddress();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }

                }

                data.setCustomer(customerAddress.getCustomer());
                data.setPrimaryStatus(customerAddress.getPrimaryStatus() != null ? customerAddress.getPrimaryStatus() : 0);
                data.setCountry(customerAddress.getCountry());
                data.setProvince(customerAddress.getProvince());
                data.setDistrict(customerAddress.getDistrict());
                data.setCommune(customerAddress.getCommune());
                data.setAddress(customerAddress.getAddress());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                customerAddressRepository.save(data);

            }

        }
    }

}

