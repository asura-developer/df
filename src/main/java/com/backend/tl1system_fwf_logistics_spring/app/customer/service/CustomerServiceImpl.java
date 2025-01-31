
package com.backend.tl1system_fwf_logistics_spring.app.customer.service;

import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerDao;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddress;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.service.CustomerAddressService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerDao customerDao;
    private final CustomerRepository customerRepository;
    private final CustomerAddressService customerAddressService;
    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? customerDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> customer = customerDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : customer.size()), customer);
    }

    @Override
    public Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, List<ColumnUtil> columnData){

        // Data
        List<Map<String, Object>> customers = customerDao.export(headers, filter, fields, sorting);

        // Match Data & Columns
        List<Map<String, Object>> rowData = new ArrayList<>();

        for (Map<String, Object> customer : customers) {

            Map<String, Object> row = new LinkedHashMap<>();

            for(ColumnUtil column : columnData){

                if(column.getField() != null) { row.put(column.getField(), customer.get(column.getField()));}
            }

            rowData.add(row);
        }

        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("columnData", columnData);
        exportData.put("rowData", rowData);

        return exportData;
    }

    @Override
    public Map<String, Object> getDetailBycustomerId(Headers headers, UUID customerId) {
        return customerDao.getDetailByCustomerId(headers, customerId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, Customer customer) {

        // CUSTOMER ADDRESS
        List<CustomerAddress> customerAddresses = new ArrayList<>(customer.getCustomerAddresses());

        // CUSTOMER
        customerRepository.save(customer);

        for (CustomerAddress customerAddress : customerAddresses) {

            customerAddress.setCustomer(customer);
        }

        customerAddressService.saveAll(headers, customerAddresses, customer.getDeletedCustomerAddressIds());

        return customer.getCustomerId();
    }
}

