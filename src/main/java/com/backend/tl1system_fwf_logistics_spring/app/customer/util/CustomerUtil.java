package com.backend.tl1system_fwf_logistics_spring.app.customer.util;

import com.backend.tl1system_fwf_logistics_spring.app.commune.model.Commune;
import com.backend.tl1system_fwf_logistics_spring.app.commune.repository.CommuneRepository;
import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
import com.backend.tl1system_fwf_logistics_spring.app.country.repository.CountryRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;

import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddress;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddressCreateDto;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.repository.CustomerAddressRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.util.CustomerAddressUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.model.District;
import com.backend.tl1system_fwf_logistics_spring.app.district.repository.DistrictRepository;
import com.backend.tl1system_fwf_logistics_spring.app.province.model.Province;
import com.backend.tl1system_fwf_logistics_spring.app.province.repository.ProvinceRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.*;

import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Component
@ExtensionMethod(Extension.class)
public class CustomerUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CustomerRepository customerRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CustomerMapStruct customerMapStruct;
    private PasswordUtil passwordUtil;
    private PasswordEncoder passwordEncoder;
    private CountryRepository countryRepository;
    private ProvinceRepository provinceRepository;
    private DistrictRepository districtRepository;
    private CommuneRepository communeRepository;
    private CustomerAddressRepository customerAddressRepository;
    private CustomerAddressUtil customerAddressUtil;
    private AuthorityUtil authorityUtil;
    private SalesmanRepository salesmanRepository;


    public CustomerUtil(CustomerMapStruct customerMapStruct) {
        this.customerMapStruct = customerMapStruct;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setSqlUtil(SqlUtil sqlUtil) {
        this.sqlUtil = sqlUtil;
    }
    @Autowired
    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    @Autowired
    public void setCountryRepository(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Autowired
    public void setProvinceRepository(ProvinceRepository provinceRepository) {
        this.provinceRepository = provinceRepository;
    }

    @Autowired
    public void setDistrictRepository(DistrictRepository districtRepository) {
        this.districtRepository = districtRepository;
    }

    @Autowired
    public void setCommuneRepository(CommuneRepository communeRepository) {
        this.communeRepository = communeRepository;
    }
    @Autowired
    public void setCustomerAddressRepository(CustomerAddressRepository customerAddressRepository) {
        this.customerAddressRepository = customerAddressRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setPasswordUtil(PasswordUtil passwordUtil) {
        this.passwordUtil = passwordUtil;
    }
    @Autowired
    public void setPasswordEncoder(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    @Autowired
    public void setCustomerAddressUtil(CustomerAddressUtil customerAddressUtil) {
        this.customerAddressUtil = customerAddressUtil;
    }
    @Autowired
    public void setSalesmanRepository(SalesmanRepository salesmanRepository) {
        this.salesmanRepository = salesmanRepository;
    }
    @Autowired
    public void setAuthorityUtil(AuthorityUtil authorityUtil) {
        this.authorityUtil = authorityUtil;
    }

    private String generateAccountNumber() {

        int accountNumber;

        do {

            accountNumber = new Random().nextInt(1000001, 9999999);

        } while (sqlUtil.findRecordExistString("customer", "account_number", Integer.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }

    private List<String> listingDefaultFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("csm.customer_id");
        fields.add("csm.account_number");
        fields.add("csm.username");
        fields.add("csm.customer_name");
        fields.add("csm.full_name");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CustomerFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("excludeCustomerIds", filterDto != null && filterDto.excludeCustomerIds() != null ? filterDto.excludeCustomerIds() : new ArrayList<>());
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("subCompanyIds", filterDto != null && filterDto.subCompanyIds() != null ? filterDto.subCompanyIds() : new ArrayList<>());

        filter.put("branchIds", filterDto != null && filterDto.branchIds() != null ? filterDto.branchIds() : new ArrayList<>());
        filter.put("operationBranchIds", filterDto != null && filterDto.operationBranchIds() != null ? filterDto.operationBranchIds() : new ArrayList<>());

        filter.put("companyCustomerPlatformIds", filterDto != null && filterDto.companyCustomerPlatformIds() != null ? filterDto.companyCustomerPlatformIds() : new ArrayList<>());
        filter.put("companyCustomerTypeIds", filterDto != null && filterDto.companyCustomerTypeIds() != null ? filterDto.companyCustomerTypeIds() : new ArrayList<>());
        filter.put("salesReferenceIds", filterDto != null && filterDto.salesReferenceIds() != null ? filterDto.salesReferenceIds() : new ArrayList<>());

        filter.put("nationalIdNumbers", filterDto != null && filterDto.nationalIdNumbers() != null ? filterDto.nationalIdNumbers() : new ArrayList<>());
        filter.put("passportNumbers", filterDto != null && filterDto.passportNumbers() != null ? filterDto.passportNumbers() : new ArrayList<>());

        filter.put("customerCodes", filterDto != null && filterDto.customerCodes() != null ? filterDto.customerCodes() : new ArrayList<>());
        filter.put("accountNumbers", filterDto != null && filterDto.accountNumbers() != null ? filterDto.accountNumbers() : new ArrayList<>());
        filter.put("usernames", filterDto != null && filterDto.usernames() != null ? filterDto.usernames() : new ArrayList<>());
        filter.put("customerName", filter != null && filterDto.customerName() != null ? filterDto.customerName() : null);
        filter.put("phoneNumber", filter != null && filterDto.phoneNumber() != null ? filterDto.phoneNumber() : null);
        filter.put("email", filter != null && filterDto.email() != null ? filterDto.email() : null);

        filter.put("contactPerson", filter != null && filterDto.contactPerson() != null ? filterDto.contactPerson() : null);
        filter.put("contactPhone", filter != null && filterDto.contactPhone() != null ? filterDto.contactPhone() : null);

        filter.put("parentCustomerStatus", filter != null && filterDto.parentCustomerStatus() != null ? filterDto.parentCustomerStatus() : null);

        filter.put("createdFromAt", filterDto != null && filterDto.createdFromAt() != null ? filterDto.createdFromAt() : null);
        filter.put("createdToAt", filterDto != null && filterDto.createdToAt() != null ? filterDto.createdToAt() : null);

        filter.put("activeStatus", filterDto != null && filterDto.activeStatus() != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null && filterDto.enableStatus() != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting, Integer convertTimezoneStatus){

        List<String> fields = new ArrayList<>();
        List<String> fieldGenerated = new ArrayList<>();

        // Default Field
        fields = listingDefaultFields(headers);

        if(requestFields != null) {

            if (requestFields.size() == 1 && requestFields.get(0).equals("*")) {

                fields = listingAllFields(headers);

            } else {

                if(sorting != null) {

                    // Merge requestFields + sortingField
                    for (Map<String, String> stringStringMap : sorting) {

                        requestFields.add(stringStringMap.get("field"));
                    }
                }

                // Add required fields
                for (String requestField : requestFields) {

                    switch (requestField) {

                        case "customerCode":
                            fields.add("customerCode");
                            break;

                        case "firstName":
                            fields.add("csm.first_name");
                            break;

                        case "lastName":
                            fields.add("csm.last_name");
                            break;

                        case "gender":
                            fields.add("csm.gender");
                            break;

                        case "phoneNumber":
                            fields.add("csm.phone_number");
                            break;

                        case "email":
                            fields.add("csm.email");
                            break;

                        case "address":
                            fields.add("csm.address");
                            break;

                        case "contactPerson":
                            fields.add("csm.contact_person");
                            break;

                        case "contactPhone":
                            fields.add("csm.contact_phone");
                            break;

                        case "contactEmail":
                            fields.add("csm.contact_email");
                            break;

                        case "contactAddress":
                            fields.add("csm.contact_address");
                            break;

                        case "company":
                        case "companyTitle":
                            fields.add("cpn.company_id");
                            fields.add("cpn.company_code");
                            fields.add("COALESCE(cpnt.company_title, cpn.company_title) as company_title_lang");

                            break;

                        case "subCompany":
                        case "subCompanyTitle":
                            fields.add("scpn.sub_company_id");
                            fields.add("scpn.sub_company_code");
                            fields.add("COALESCE(scpnt.sub_company_title, scpn.sub_company_title) as sub_company_title_lang");
                            break;

                        case "branch":
                            fields.add("(brn.branch_id) as brn_branch_id");
                            fields.add("(brn.branch_code) as brn_branch_code");
                            fields.add("COALESCE(brnt.branch_title, brn.branch_title) as brn_branch_title");
                            break;

                        case "operationBranch":
                            fields.add("(opsbrn.branch_id) as opsbrn_branch_id");
                            fields.add("(opsbrn.branch_code) as opsbrn_branch_code");
                            fields.add("COALESCE(opsbrnt.branch_title, opsbrn.branch_title) as opsbrn_branch_title");
                            break;

                        case "companyCustomerPlatform":
                        case "customerPlatformTitle":
                            fields.add("ccp.company_customer_platform_id");
                            fields.add("ccp.company_customer_platform_code");
                            fields.add("COALESCE(ccpt.customer_platform_title, ccp.customer_platform_title) as customer_platform_title_lang");
                            break;

                        case "companyCustomerType":
                        case "customerTypeTitle":
                            fields.add("cct.company_customer_type_id");
                            fields.add("cct.company_customer_type_code");
                            fields.add("COALESCE(cctt.customer_type_title, cct.customer_type_title) as customer_type_title_lang");
                            break;

                        case "nationalIdNumber":
                            fields.add("csm.national_id_number");
                            break;

                        case "nationalIdImage":
                            fields.add("csm.national_id_image_id");
                            break;

                        case "passportNumber":
                            fields.add("csm.passport_number");
                            break;

                        case "passportImage":
                            fields.add("csm.passport_image_id");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when csm.active_at <= now() and (csm.expire_at > now() or csm.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("csm.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(csm.created_by) as csm_created_by");
                            fields.add("(csmcrb.username) as csm_created_by_username");
                            fields.add("(csmcrb.full_name) as csm_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((csm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as csm_created_at");
                            } else {
                                fields.add("(csm.created_at) as csm_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(csm.created_by) as csm_created_by");
                            fields.add("(csmcrb.username) as csm_created_by_username");
                            fields.add("(csmcrb.full_name) as csm_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((csm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as csm_created_at");
                            } else {
                                fields.add("(csm.created_at) as csm_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(csm.updated_by) as csm_updated_by");
                            fields.add("(csmupb.username) as csm_updated_by_username");
                            fields.add("(csmupb.full_name) as csm_updated_by_full_name");
                            fields.add("(csm.updated_at) as csm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(csm.updated_by) as csm_updated_by");
                            fields.add("(csmupb.username) as csm_updated_by_username");
                            fields.add("(csmupb.full_name) as csm_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(csm.updated_at) as csm_updated_at");
                            break;

                        default:
                            break;
                    }
                }
            }
        }

        // Unique fields
        HashSet<String> tableFields = new HashSet<>(fields);
        fieldGenerated = new ArrayList<>(new HashSet<>(tableFields));

        return fieldGenerated;
    }

    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting){

        List<Map<String, String>> sortFields = new ArrayList<>();

        if(sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "accountNumber":
                        sort.put("field", "csm.account_number");
                        sortFields.add(sort);
                        break;

                    case "username":
                        sort.put("field", "csm.username");
                        sortFields.add(sort);
                        break;

                    case "customerName":
                        sort.put("field", "csm.customer_name");
                        sortFields.add(sort);
                        break;

                    case "firstName":
                        sort.put("field", "csm.first_name");
                        sortFields.add(sort);
                        break;

                    case "lastName":
                        sort.put("field", "csm.last_name");
                        sortFields.add(sort);
                        break;

                    case "fullName":
                        sort.put("field", "csm.full_name");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "csm.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "csm.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "csm.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "csm.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByCustomerId(Headers headers, UUID customerId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("customer as csm");

        sql.WHERE("csm.customer_id = " + appUtil.uuidToStringWithQuote(customerId));
        sql.WHERE("csm.deleted_status = 0");

        sql.SELECT("csm.customer_id");
        sql.SELECT("csm.account_number");
        sql.SELECT("csm.username");
        sql.SELECT("csm.full_name");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("customerId", appUtil.hasColumn(rs, "customer_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("username", appUtil.hasColumn(rs, "username"));
            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CUSTOMER_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Customer customerCreateDtoTocustomer(CustomerCreateDto createDto){

        Customer customer = customerMapStruct.customerCreateDtoToCustomer(createDto);

        Integer expireInSeconds = createDto.passwordExpireInSecond() != null && createDto.passwordExpireInSecond() > 0 ? createDto.passwordExpireInSecond() : null;

        int passwordNeverExpire = createDto.passwordNeverExpire() != null ? createDto.passwordNeverExpire() : 0;

        if ((expireInSeconds != null) && passwordNeverExpire != 1) {

            // Convert minutes to Duration
            Duration duration = Duration.ofSeconds(expireInSeconds);

            // Add the duration to the current LocalDateTime
            LocalDateTime passwordExpiryTime = LocalDateTime.now().plus(duration);

            // Set the expiry time on the userAuth object
            customer.setPasswordExpireAt(passwordExpiryTime);
        } else {

            customer.setPasswordExpireAt(null);
            customer.setPasswordExpireInSecond(null);
        }

        if (createDto.parentCustomerId() == null){
            customer.setParentCustomer(null);
        }

        if (createDto.salesmanTeamId() == null) {
            customer.setSalesmanTeam(null);
        }

        if (createDto.companyPaymentMethodId() == null) {
            customer.setCompanyPaymentMethod(null);
        }

        if (createDto.nationalIdImageId() == null) {
            customer.setNationalIdImage(null);
        }

        if (createDto.passportImageId() == null) {
            customer.setPassportImage(null);
        }

        if(createDto.branchId() == null) {
            customer.setBranch(null);
        }

        if (createDto.operationBranchId() == null) {
            customer.setOperationBranch(null);
        }

        if (createDto.companyCustomerPlatformId() == null) {
            customer.setCompanyCustomerPlatform(null);
        }

        if (createDto.companyCustomerTypeId() == null) {
            customer.setCompanyCustomerType(null);
        }

        if (createDto.countryId() == null) {
            customer.setCountry(null);
        }

        if (createDto.provinceId() == null) {
            customer.setProvince(null);
        }

        if (createDto.districtId() == null) {
            customer.setDistrict(null);
        }

        if (createDto.communeId() == null) {
            customer.setCommune(null);
        }

        if (createDto.customerAddresses() != null && !createDto.customerAddresses().isEmpty()) {

            List<CustomerAddress> customerAddresses = new ArrayList<>();
            for (CustomerAddressCreateDto customerAddressCreateDto : createDto.customerAddresses()) {

                CustomerAddress customerAddress = customerAddressUtil.customerAddressCreateDtoToCustomerAddress(customerAddressCreateDto);

                customerAddress.setCustomer(customer);
                customerAddresses.add(customerAddress);
            }

            customer.setCustomerAddresses(customerAddresses);
        }

        return customer;
    }

    public Customer customerUpdateDtoTocustomer(CustomerUpdateDto updateDto) {

        Customer customer = customerMapStruct.customerUpdateDtoToCustomer(updateDto);

        Integer expireInSeconds = updateDto.passwordExpireInSecond() != null && updateDto.passwordExpireInSecond() > 0 ? updateDto.passwordExpireInSecond() : null;

        int passwordNeverExpire = updateDto.passwordNeverExpire() != null ? updateDto.passwordNeverExpire() : 0;

        if ((expireInSeconds != null) && passwordNeverExpire != 1) {

            // Convert minutes to Duration
            Duration duration = Duration.ofSeconds(expireInSeconds);

            // Add the duration to the current LocalDateTime
            LocalDateTime passwordExpiryTime = LocalDateTime.now().plus(duration);

            // Set the expiry time on the userAuth object
            customer.setPasswordExpireAt(passwordExpiryTime);

        } else {

            customer.setPasswordExpireAt(null);
            customer.setPasswordExpireInSecond(null);
        }

        if (updateDto.parentCustomerId() == null){
            customer.setParentCustomer(null);
        }

        if (updateDto.salesmanTeamId() == null) {
            customer.setSalesmanTeam(null);
        }

        if (updateDto.companyPaymentMethodId() == null) {
            customer.setCompanyPaymentMethod(null);
        }

        if (updateDto.nationalIdImageId() == null) {
            customer.setNationalIdImage(null);
        }

        if (updateDto.passportImageId() == null) {
            customer.setPassportImage(null);
        }

        if(updateDto.branchId() == null) {
            customer.setBranch(null);
        }

        if (updateDto.operationBranchId() == null) {
            customer.setOperationBranch(null);
        }

        if (updateDto.companyCustomerPlatformId() == null) {
            customer.setCompanyCustomerPlatform(null);
        }

        if (updateDto.companyCustomerTypeId() == null) {
            customer.setCompanyCustomerType(null);
        }

        if (updateDto.countryId() == null) {
            customer.setCountry(null);
        }

        if (updateDto.provinceId() == null) {
            customer.setProvince(null);
        }

        if (updateDto.districtId() == null) {
            customer.setDistrict(null);
        }

        if (updateDto.communeId() == null) {
            customer.setCommune(null);
        }

        if (updateDto.customerAddresses() != null && !updateDto.customerAddresses().isEmpty()) {

            List<CustomerAddress> customerAddresses = new ArrayList<>();
            for (CustomerAddressCreateDto customerAddressCreateDto : updateDto.customerAddresses()) {

                CustomerAddress customerAddress = customerAddressUtil.customerAddressCreateDtoToCustomerAddress(customerAddressCreateDto);

                customerAddress.setCustomer(customer);
                customerAddresses.add(customerAddress);
            }

            customer.setCustomerAddresses(customerAddresses);
        }
        return customer;
    }

    public void createValidation(Headers headers, CustomerCreateDto createDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (Strings.isNotBlank(createDto.accountNumber())){

            if (createDto.accountNumber().trim().replace(" ", "").length() != 7){

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACCOUNT_NUMBER_MUSE_BE_7_CHARACTERS") + " :(" + createDto.accountNumber() + ").";
            }
            else {

                Customer customer = customerRepository.findByAccountNumber(createDto.accountNumber());

                if (customer != null){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACCOUNT_NUMBER_ALREADY_EXIST") + " :(" + createDto.accountNumber() + ").";

                }

            }
        }

        // CHECK USERNAME EXIST
        Customer customerExist = customerRepository.findByUsername(createDto.username().trim());
        if (!errStatus && customerExist != null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_ALREADY_EXIST") + " :(" + createDto.username() + ").";
        }

        if (!errStatus && Strings.isNotBlank(createDto.verifyPhoneNumber())) {
            Customer verifyPhoneNumber = customerRepository.findByVerifyPhoneNumber(createDto.verifyPhoneNumber().trim().replace(" ", ""));
            if (verifyPhoneNumber != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VERIFY_PHONE_NUMBER_ALREADY_EXIST") + " :(" + createDto.verifyPhoneNumber() + ").";
            }
        }

        if (!errStatus && Strings.isNotBlank(createDto.verifyEmail())) {
            Customer verifyEmail = customerRepository.findByVerifyEmail(createDto.verifyEmail().trim().replace(" ", ""));
            if (verifyEmail != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VERIFY_EMAIL_ALREADY_EXIST") + " :(" + createDto.verifyEmail() + ").";
            }
        }

        // PASSWORD POLICY
        if (!errStatus && !passwordUtil.isValidLength(createDto.password())) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_INVALID");
        }

        //CHECK PASSWORD NEVER EXPIRE
        int passwordNeverExpire = createDto.passwordNeverExpire() != null ? createDto.passwordNeverExpire() : 0;

        if (passwordNeverExpire == 0) {

            Integer expireInMinutes = createDto.passwordExpireInSecond() != null ? createDto.passwordExpireInSecond() : null;
            if (expireInMinutes == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_EXPIRE_IN_REQUIRED");
            }
            else if (createDto.passwordExpireInSecond() <= 0){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRE_PASSWORD_EXPIRE_IN_GREATER_THAN_0");
            }
        }

        // CHECK CUSTOMER ADDRESS
        if (createDto.customerAddresses() != null && !createDto.customerAddresses().isEmpty()) {

            for (CustomerAddressCreateDto customerAddressCreateDto : createDto.customerAddresses()) {

                if (!errStatus && customerAddressCreateDto.countryId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COUNTRY_ID_REQUIRED");
                }

                Country country = countryRepository.findCountryByCountryIdActive(customerAddressCreateDto.countryId());
                if (!errStatus && country == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COUNTRY_ID_NOT_FOUND") + " :(" + customerAddressCreateDto.countryId() + ").";
                }

                if (!errStatus && customerAddressCreateDto.provinceId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PROVINCE_ID_REQUIRED");
                }

                Province province = provinceRepository.findProvinceByProvinceIdActive(customerAddressCreateDto.provinceId());
                if (!errStatus && province == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PROVINCE_ID_NOT_FOUND") + " :(" + customerAddressCreateDto.provinceId() + ").";
                }

                if (!errStatus && customerAddressCreateDto.districtId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISTRICT_ID_REQUIRED");
                }

                District district = districtRepository.findDistrictByDistrictIdActive(customerAddressCreateDto.districtId());
                if (!errStatus && district == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISTRICT_ID_NOT_FOUND") + " :(" + customerAddressCreateDto.districtId() + ").";
                }

                // NOT REQUIRED BUT IF EXIST MUST BE VALID
                if (customerAddressCreateDto.communeId() != null){

                    Commune commune = communeRepository.findCommuneByCommuneIdActive(customerAddressCreateDto.communeId());
                    if (!errStatus && commune == null) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMMUNE_ID_NOT_FOUND") + " :(" + customerAddressCreateDto.communeId() + ").";
                    }
                }
            }
        }
        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void updateValidation(Headers headers, CustomerUpdateDto updateDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Customer customer = customerRepository.findByCustomerId(updateDto.customerId());

        // CHECK USER AUTH ID VALID
        if (!errStatus && customer == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND") + " :(" + updateDto.customerId() + ").";
        }

        // CHECK PARENT CUSTOMER ID IS VALID
        if (!errStatus && updateDto.customerId().equals(updateDto.parentCustomerId())) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PARENT_CUSTOMER_ID_INVALID") + " :(" + updateDto.customerId() + ").";
        }

        if (!errStatus && Strings.isNotBlank(updateDto.verifyPhoneNumber())) {
            Customer verifyPhoneNumber = customerRepository.findByVerifyPhoneNumber(updateDto.verifyPhoneNumber().trim().replace(" ", ""), updateDto.customerId());
            if (verifyPhoneNumber != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VERIFY_PHONE_NUMBER_ALREADY_EXIST") + " :(" + updateDto.verifyPhoneNumber() + ").";
            }
        }

        if (!errStatus && Strings.isNotBlank(updateDto.verifyEmail())) {
            Customer verifyEmail = customerRepository.findByVerifyEmail(updateDto.verifyEmail().trim().replace(" ", ""), updateDto.customerId());
            if (verifyEmail != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VERIFY_EMAIL_ALREADY_EXIST") + " :(" + updateDto.verifyEmail() + ").";
            }
        }

        // PASSWORD POLICY
        if (!errStatus && !passwordUtil.isValidLength(updateDto.password())) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_INVALID");
        }

        //CHECK PASSWORD NEVER EXPIRE
        int passwordNeverExpire = updateDto.passwordNeverExpire() != null ? updateDto.passwordNeverExpire() : 0;

        if (passwordNeverExpire == 0) {

            Integer expireInMinutes = updateDto.passwordExpireInSecond() != null ? updateDto.passwordExpireInSecond() : null;
            if (expireInMinutes == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_EXPIRE_IN_REQUIRED");
            }
            else if (updateDto.passwordExpireInSecond() <= 0){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRE_PASSWORD_EXPIRE_IN_GREATER_THAN_0");
            }
        }

        // CHECK USERNAME EXIST
        Customer customerExist = customerRepository.findByUsername(updateDto.username().trim(), updateDto.customerId());

        if (!errStatus && customerExist != null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_ALREADY_EXIST") + " :(" + updateDto.username() + ").";
        }

        // CHECK CUSTOMER ADDRESS ID VALID
        if (updateDto.customerAddresses() != null && !updateDto.customerAddresses().isEmpty()) {

            for (CustomerAddressCreateDto customerAddressDto : updateDto.customerAddresses()) {

                if (!errStatus && customerAddressDto.countryId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COUNTRY_ID_REQUIRED");
                }

                Country country = countryRepository.findCountryByCountryIdActive(customerAddressDto.countryId());
                if (!errStatus && country == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COUNTRY_ID_NOT_FOUND") + " :(" + customerAddressDto.countryId() + ").";
                }

                if (!errStatus && customerAddressDto.provinceId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PROVINCE_ID_REQUIRED");
                }

                Province province = provinceRepository.findProvinceByProvinceIdActive(customerAddressDto.provinceId());
                if (!errStatus && province == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PROVINCE_ID_NOT_FOUND") + " :(" + customerAddressDto.provinceId() + ").";
                }

                if (!errStatus && customerAddressDto.districtId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISTRICT_ID_REQUIRED");
                }

                District district = districtRepository.findDistrictByDistrictIdActive(customerAddressDto.districtId());
                if (!errStatus && district == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISTRICT_ID_NOT_FOUND") + " :(" + customerAddressDto.districtId() + ").";
                }

                // NOT REQUIRED BUT IF EXIST MUST BE VALID
                if (customerAddressDto.communeId() != null) {

                    Commune commune = communeRepository.findCommuneByCommuneIdActive(customerAddressDto.communeId());
                    if (!errStatus && commune == null) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMMUNE_ID_NOT_FOUND") + " :(" + customerAddressDto.communeId() + ").";
                    }
                }

                // VERIFY CUSTOMER AND CUSTOMER ADDRESS
                if ( customerAddressDto.customerAddressId() != null){

                    CustomerAddress customerAddress = customerAddressRepository.findCustomerAddressByCustomerAddressId(customerAddressDto.customerAddressId());

                    if (customerAddress != null){

                        if (!errStatus && !customerAddress.getCustomer().getCustomerId().equals(updateDto.customerId())){

                            errStatus = true;
                            errCode = HttpStatus.NOT_FOUND;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ADDRESS_ID_NOT_FOUND") + " :(" + customerAddressDto.customerAddressId() + ").";
                        }
                    }

                }
            }
        }

        // VERIFY CUSTOMER ADDRESS DELETE
        if (!errStatus && updateDto.deletedCustomerAddressIds()!=null){

            for (UUID customerAddressId : updateDto.deletedCustomerAddressIds()){

                CustomerAddress customerAddress = customerAddressRepository.findCustomerAddressByCustomerAddressId(customerAddressId);

                if (customerAddress == null){

                    errStatus = true;
                    errCode = HttpStatus.NOT_FOUND;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ADDRESS_ID_NOT_FOUND") + " :(" + customerAddressId + ").";
                }
            }
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public Customer data(Headers headers, Customer customer, Integer updateStatus){

        Customer data = null;

        if (updateStatus == 0) {

            data = new Customer();

            data.setCompany(headers.getCompany());
            data.setSubCompany(headers.getSubCompany());

            data.setAccountNumber(Strings.isNotBlank(customer.getAccountNumber()) ? customer.getAccountNumber().trim().replace(" ", "") : generateAccountNumber());
            data.setUsername(customer.getUsername().strAccept(36).replace(" ", "").trim().toLowerCase());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());

        } else {

            data = customerRepository.findByCustomerId(customer.getCustomerId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        if (!customer.getPassword().equals(customer.getAuthPassword())) {

            data.setPassword(passwordEncoder.encode(customer.getPassword()));
            data.setSecretPassword(customer.getPassword().strAccept(250));

            if (updateStatus == 1) {
                data.setLastChangePasswordAt(headers.getOperatedAt());
            }
        }

        data.setCustomerName(customer.getCustomerName());
        data.setFirstName(customer.getFirstName().strAccept(36));
        data.setLastName(customer.getLastName().strAccept(36));
        data.setFullName(customer.getFullName().strAccept(120));
        data.setGender(customer.getGender());
        data.setPhoneNumber(customer.getPhoneNumber().strAccept(100));
        data.setEmail(customer.getEmail().strAccept(100));
        data.setAddress(customer.getAddress().strAccept(250));

        data.setForceChangePassword(customer.getForceChangePassword() != null ? customer.getForceChangePassword() : 0);
        data.setAllowChangePassword(customer.getAllowChangePassword() != null ? customer.getAllowChangePassword() : 0 );
        data.setPasswordExpireAt(customer.getPasswordExpireAt());
        data.setPasswordExpireInSecond(customer.getPasswordExpireInSecond());

        if (updateStatus == 0){
            if (Strings.isNotBlank(customer.getVerifyEmail())) {
                data.setVerifyEmail(customer.getVerifyEmail().trim().replace(" ", "").strAccept(100));
                data.setVerifyEmailAt(headers.getOperatedAt());
            }
            if (Strings.isNotBlank(customer.getVerifyPhoneNumber())) {
                data.setVerifyPhoneNumber(customer.getVerifyPhoneNumber().trim().replace(" ", "").strAccept(50));
                data.setVerifyPhoneNumberAt(headers.getOperatedAt());
            }

        }
        else {
            if (Strings.isNotBlank(customer.getVerifyEmail())) {
                if (Strings.isBlank(data.getVerifyEmail())) {
                    data.setVerifyEmail(customer.getVerifyEmail().trim().replace(" ", "").strAccept(100));
                    data.setVerifyEmailAt(headers.getOperatedAt());
                }
                else {
                    if (!data.getVerifyEmail().equals(customer.getVerifyEmail())){
                        data.setVerifyEmail(customer.getVerifyEmail().trim().replace(" ", "").strAccept(100));
                        data.setVerifyEmailAt(headers.getOperatedAt());
                    }
                }
            }
            else {
                data.setVerifyEmail(null);
            }

            if (Strings.isNotBlank(customer.getVerifyPhoneNumber())) {
                if (Strings.isBlank(data.getVerifyPhoneNumber())) {
                    data.setVerifyPhoneNumber(customer.getVerifyPhoneNumber().trim().replace(" ", "").strAccept(50));
                    data.setVerifyPhoneNumberAt(headers.getOperatedAt());
                }
                else {
                    if (!data.getVerifyPhoneNumber().equals(customer.getVerifyPhoneNumber())){
                        data.setVerifyPhoneNumber(customer.getVerifyPhoneNumber().trim().replace(" ", "").strAccept(50));
                        data.setVerifyPhoneNumberAt(headers.getOperatedAt());
                    }
                }
            }
            else {
                data.setVerifyPhoneNumber(null);
            }
        }


        data.setContactPerson(customer.getContactPerson().strAccept(100));
        data.setContactPhone(customer.getContactPhone().strAccept(100));
        data.setContactEmail(customer.getContactEmail().strAccept(100));
        data.setCountry(customer.getCountry());
        data.setProvince(customer.getProvince());
        data.setDistrict(customer.getDistrict());
        data.setCommune(customer.getCommune());
        data.setContactAddress(customer.getContactAddress().strAccept(250));

        data.setNationalIdNumber(customer.getNationalIdNumber());
        data.setNationalIdExpireDate(customer.getNationalIdExpireDate());
        data.setNationalIdImage(customer.getNationalIdImage());
        data.setPassportNumber(customer.getPassportNumber());
        data.setPassportExpireDate(customer.getPassportExpireDate());
        data.setPassportImage(customer.getPassportImage());

        data.setMapLatitude(customer.getMapLatitude());
        data.setMapLongitude(customer.getMapLongitude());
        data.setPostalCode(customer.getPostalCode());
        data.setPodAtBranchStatus(customer.getPodAtBranchStatus() != null ? customer.getPodAtBranchStatus() : 0);

        data.setBranch(customer.getBranch());
        data.setOperationBranch(customer.getOperationBranch());

        data.setCompanyPaymentMethod(customer.getCompanyPaymentMethod());
        data.setPaymentMethodRemark(customer.getPaymentMethodRemark());
        data.setCodEndorsedAccountNumber(customer.getCodEndorsedAccountNumber());
        data.setCodEndorsedAccountRef(customer.getCodEndorsedAccountRef());
        data.setCodEndorsedAccountRemark(customer.getCodEndorsedAccountRemark());
        data.setCodCollectedCommission(customer.getCodCollectedCommission());

        if (authorityUtil.verify(headers, List.of("APCCSM"), 0)) {
            data.setParentCustomer(customer.getParentCustomer());
            data.setCompanyCustomerPlatform(customer.getCompanyCustomerPlatform());
        }
        data.setCompanyCustomerType(customer.getCompanyCustomerType());
        data.setSalesmanTeam(customer.getSalesmanTeam());

        data.setRemarkDescription(customer.getRemarkDescription().strAccept(1000));

        data.setActiveAt(customer.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), customer.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(customer.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), customer.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(customer.getEnableStatus() != null ? customer.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        // CUSTOMER ADDRESS DATA
        List<UUID> deletedCustomerAddressIds = customer.getDeletedCustomerAddressIds() != null ? appUtil.excludeUUIDBlank(customer.getDeletedCustomerAddressIds()) : new ArrayList<>();

        List<CustomerAddress> customerAddresses = customer.getCustomerAddresses() != null ? customer.getCustomerAddresses() : new ArrayList<>();

        // REMOVE CUSTOMER ADDRESS DUPLICATE VALUE
        List<CustomerAddress> newCustomerAddresses = new ArrayList<>();

        for (CustomerAddress customerAddress : customerAddresses) {

            boolean exist = false;

            for (int j = 0; j <= newCustomerAddresses.size() - 1; j++) {

                boolean sameCountry = customerAddress.getCountry().getCountryId().equals(newCustomerAddresses.get(j).getCountry().getCountryId());
                boolean sameProvince = customerAddress.getProvince().getProvinceId().equals(newCustomerAddresses.get(j).getProvince().getProvinceId());
                boolean sameDistrict = customerAddress.getDistrict().getDistrictId().equals(newCustomerAddresses.get(j).getDistrict().getDistrictId());
                boolean sameCommune = Objects.equals(
                        customerAddress.getCommune() != null ? customerAddress.getCommune().getCommuneId() : null,
                        newCustomerAddresses.get(j).getCommune() != null ? newCustomerAddresses.get(j).getCommune().getCommuneId() : null
                );
                boolean sameAddress = customerAddress.getAddress().equals(newCustomerAddresses.get(j).getAddress());

                if (sameCountry && sameProvince && sameDistrict && sameAddress && sameCommune) {
                    exist = true;
                    break;
                }
            }

            if (!exist) {
                newCustomerAddresses.add(customerAddress);
            }

        }

        customerAddresses = newCustomerAddresses;

        for (CustomerAddress customerAddress : customerAddresses) {

            if (customer.getCustomerId() != null){

                CustomerAddress customerAddressExist = customerAddressRepository.findCustomerAddressByExistInCustomer(customerAddress.getCustomerAddressId(), customer.getCustomerId());

                // REPLACE CUSTOMER ADDRESS ID IF EXIST IN CUSTOMER
                if (customerAddressExist != null){

                    customerAddress.setCustomerAddressId(customerAddressExist.getCustomerAddressId());

                }

                // REMOVE CUSTOMER ADDRESS ID IF EXIST IN DELETED

                boolean deleteExist = false;
                for (UUID deletedCustomerAddressId : deletedCustomerAddressIds) {

                    if (customerAddress.getCustomerAddressId().equals(deletedCustomerAddressId)){

                        deleteExist = true;
                        break;
                    }
                }

                if (!deleteExist){

                    deletedCustomerAddressIds = appUtil.removeArrayElement(deletedCustomerAddressIds, customerAddress.getCustomerAddressId());

                }

            }
            else {

                customerAddress.setCustomerAddressId(null);
            }

        }

        data.setCustomerAddresses(customerAddresses);
        data.setDeletedCustomerAddressIds(deletedCustomerAddressIds);

        return data;
    }
}


