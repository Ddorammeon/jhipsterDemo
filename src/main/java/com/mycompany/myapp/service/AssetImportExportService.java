package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*;
import com.mycompany.myapp.domain.enumeration.AssetStatus;
import com.mycompany.myapp.repository.*;
import com.mycompany.myapp.service.criteria.AssetCriteria;
import com.mycompany.myapp.service.dto.*;
import com.mycompany.myapp.service.mapper.*;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PushbackInputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.Optional;
import org.apache.commons.csv.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class AssetImportExportService {

    private static final Logger LOG = LoggerFactory.getLogger(AssetImportExportService.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("d/M/uuuu"),
        DateTimeFormatter.ofPattern("M/d/uuuu"),
        DateTimeFormatter.ofPattern("d-M-uuuu"),
        DateTimeFormatter.ofPattern("uuuu/M/d")
    );

    private static final String[] EXPORT_HEADERS = {
        "code",
        "name",
        "serialNumber",
        "model",
        "purchaseDate",
        "warrantyUntil",
        "originalCost",
        "currentValue",
        "status",
        "note",
        "categoryCode",
        "departmentCode",
        "managingDepartmentCode",
        "locationCode",
        "supplierCode",
        "manufacturerCode",
        "countryOfOriginCode",
    };

    private final AssetRepository assetRepository;
    private final AssetMapper assetMapper;
    private final AssetService assetService;
    private final AssetQueryService assetQueryService;
    private final AssetCategoryRepository assetCategoryRepository;
    private final DepartmentRepository departmentRepository;
    private final LocationRepository locationRepository;
    private final SupplierRepository supplierRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final CountryOfOriginRepository countryOfOriginRepository;
    private final AssetCategoryMapper assetCategoryMapper;
    private final DepartmentMapper departmentMapper;
    private final LocationMapper locationMapper;
    private final SupplierMapper supplierMapper;
    private final ManufacturerMapper manufacturerMapper;
    private final CountryOfOriginMapper countryOfOriginMapper;

    public AssetImportExportService(
        AssetRepository assetRepository,
        AssetMapper assetMapper,
        AssetService assetService,
        AssetQueryService assetQueryService,
        AssetCategoryRepository assetCategoryRepository,
        DepartmentRepository departmentRepository,
        LocationRepository locationRepository,
        SupplierRepository supplierRepository,
        ManufacturerRepository manufacturerRepository,
        CountryOfOriginRepository countryOfOriginRepository,
        AssetCategoryMapper assetCategoryMapper,
        DepartmentMapper departmentMapper,
        LocationMapper locationMapper,
        SupplierMapper supplierMapper,
        ManufacturerMapper manufacturerMapper,
        CountryOfOriginMapper countryOfOriginMapper
    ) {
        this.assetRepository = assetRepository;
        this.assetMapper = assetMapper;
        this.assetService = assetService;
        this.assetQueryService = assetQueryService;
        this.assetCategoryRepository = assetCategoryRepository;
        this.departmentRepository = departmentRepository;
        this.locationRepository = locationRepository;
        this.supplierRepository = supplierRepository;
        this.manufacturerRepository = manufacturerRepository;
        this.countryOfOriginRepository = countryOfOriginRepository;
        this.assetCategoryMapper = assetCategoryMapper;
        this.departmentMapper = departmentMapper;
        this.locationMapper = locationMapper;
        this.supplierMapper = supplierMapper;
        this.manufacturerMapper = manufacturerMapper;
        this.countryOfOriginMapper = countryOfOriginMapper;
    }

    @Transactional(readOnly = true)
    public byte[] exportToCsv() throws IOException {
        List<AssetDTO> assets = assetQueryService.findByCriteria(new AssetCriteria(), Pageable.unpaged()).getContent();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(0xEF);
        out.write(0xBB);
        out.write(0xBF);
        try (
            OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
            CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.builder().setHeader(EXPORT_HEADERS).build())
        ) {
            for (AssetDTO asset : assets) {
                printer.printRecord(
                    asset.getCode(),
                    asset.getName(),
                    asset.getSerialNumber(),
                    asset.getModel(),
                    formatDate(asset.getPurchaseDate()),
                    formatDate(asset.getWarrantyUntil()),
                    asset.getOriginalCost(),
                    asset.getCurrentValue(),
                    asset.getStatus(),
                    asset.getNote(),
                    refCode(asset.getCategory()),
                    refCode(asset.getDepartment()),
                    refCode(asset.getManagingDepartment()),
                    refCode(asset.getLocation()),
                    refCode(asset.getSupplier()),
                    refCode(asset.getManufacturer()),
                    refCode(asset.getCountryOfOrigin())
                );
            }
        }
        return out.toByteArray();
    }

    public AssetImportResultDTO importFromCsv(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new BadRequestAlertException("File is empty", "asset", "fileempty");
        }

        AssetImportResultDTO result = new AssetImportResultDTO();
        try (
            Reader reader = openUtf8ReaderWithoutBom(file.getInputStream());
            CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreHeaderCase(true)
                .setTrim(true)
                .setIgnoreEmptyLines(true)
                .build()
                .parse(reader)
        ) {
            int rowNum = 1;
            for (CSVRecord record : parser) {
                rowNum++;
                if (isBlankRow(record)) {
                    continue;
                }
                try {
                    importRow(record);
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } catch (Exception e) {
                    result.setErrorCount(result.getErrorCount() + 1);
                    result.getErrors().add("Dòng " + rowNum + ": " + e.getMessage());
                    LOG.warn("Import error at row {}: {}", rowNum, e.getMessage());
                }
            }
        }
        return result;
    }

    private Reader openUtf8ReaderWithoutBom(InputStream inputStream) throws IOException {
        PushbackInputStream pushbackInputStream = new PushbackInputStream(inputStream, 3);
        byte[] bom = new byte[3];
        int read = pushbackInputStream.read(bom, 0, bom.length);
        if (!(read >= 3 && bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF)) {
            if (read > 0) {
                pushbackInputStream.unread(bom, 0, read);
            }
        }
        return new InputStreamReader(pushbackInputStream, StandardCharsets.UTF_8);
    }

    private boolean isBlankRow(CSVRecord record) {
        for (String value : record) {
            if (value != null && !value.isBlank()) {
                return false;
            }
        }
        return true;
    }

    private void importRow(CSVRecord record) {
        String code = required(record, "code");
        AssetDTO dto = assetRepository.findByCode(code).map(assetMapper::toDto).orElseGet(AssetDTO::new);
        if (dto.getId() == null) {
            dto.setCode(code);
        }
        dto.setName(required(record, "name"));
        dto.setSerialNumber(get(record, "serialNumber"));
        dto.setModel(get(record, "model"));
        dto.setPurchaseDate(parseDate(get(record, "purchaseDate")));
        dto.setWarrantyUntil(parseDate(get(record, "warrantyUntil")));
        dto.setOriginalCost(new BigDecimal(required(record, "originalCost")));
        String currentValue = get(record, "currentValue");
        dto.setCurrentValue(currentValue != null && !currentValue.isBlank() ? new BigDecimal(currentValue) : null);
        dto.setStatus(AssetStatus.valueOf(required(record, "status")));
        dto.setNote(get(record, "note"));
        dto.setCategory(
            assetCategoryMapper.toDto(
                findCategory(required(record, "categoryCode")).orElseThrow(() ->
                    new IllegalArgumentException("Không tìm thấy loại tài sản: " + get(record, "categoryCode"))
                )
            )
        );
        dto.setDepartment(
            departmentMapper.toDto(
                findDepartment(required(record, "departmentCode")).orElseThrow(() ->
                    new IllegalArgumentException("Không tìm thấy đơn vị sử dụng: " + get(record, "departmentCode"))
                )
            )
        );
        String managingCode = get(record, "managingDepartmentCode");
        String managingRef = managingCode != null && !managingCode.isBlank() ? managingCode : required(record, "departmentCode");
        dto.setManagingDepartment(
            departmentMapper.toDto(
                findDepartment(managingRef).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn vị quản lý: " + managingRef))
            )
        );
        setOptionalLocation(record, dto);
        setOptionalSupplier(record, dto);
        setOptionalManufacturer(record, dto);
        setOptionalCountry(record, dto);

        if (dto.getId() != null) {
            assetService.update(dto);
        } else {
            assetService.save(dto);
        }
    }

    private void setOptionalLocation(CSVRecord record, AssetDTO dto) {
        String code = get(record, "locationCode");
        if (code != null && !code.isBlank()) {
            Location location = locationRepository
                .findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vị trí: " + code));
            dto.setLocation(locationMapper.toDto(location));
        }
    }

    private void setOptionalSupplier(CSVRecord record, AssetDTO dto) {
        String code = get(record, "supplierCode");
        if (code != null && !code.isBlank()) {
            Supplier supplier = supplierRepository
                .findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhà cung cấp: " + code));
            dto.setSupplier(supplierMapper.toDto(supplier));
        }
    }

    private void setOptionalManufacturer(CSVRecord record, AssetDTO dto) {
        String code = get(record, "manufacturerCode");
        if (code != null && !code.isBlank()) {
            Manufacturer manufacturer = manufacturerRepository
                .findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhà sản xuất: " + code));
            dto.setManufacturer(manufacturerMapper.toDto(manufacturer));
        }
    }

    private void setOptionalCountry(CSVRecord record, AssetDTO dto) {
        String code = get(record, "countryOfOriginCode");
        if (code != null && !code.isBlank()) {
            CountryOfOrigin country = countryOfOriginRepository
                .findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy xuất xứ: " + code));
            dto.setCountryOfOrigin(countryOfOriginMapper.toDto(country));
        }
    }

    private Optional<AssetCategory> findCategory(String value) {
        Optional<AssetCategory> byCode = assetCategoryRepository.findByCode(value);
        if (byCode.isPresent()) {
            return byCode;
        }
        return findByNumericId(value).flatMap(assetCategoryRepository::findById);
    }

    private Optional<Department> findDepartment(String value) {
        Optional<Department> byCode = departmentRepository.findByCode(value);
        if (byCode.isPresent()) {
            return byCode;
        }
        return findByNumericId(value).flatMap(departmentRepository::findById);
    }

    private Optional<Long> findByNumericId(String value) {
        try {
            return Optional.of(Long.parseLong(value.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private String required(CSVRecord record, String column) {
        String value = get(record, column);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Thiếu trường bắt buộc: " + column);
        }
        return value.trim();
    }

    private String get(CSVRecord record, String column) {
        String normalizedColumn = normalizeHeader(column);
        if (record.isMapped(normalizedColumn)) {
            return trimToNull(record.get(normalizedColumn));
        }
        if (record.isMapped(column)) {
            return trimToNull(record.get(column));
        }
        // Handle BOM-prefixed header from Excel-exported files
        if (record.isMapped("\uFEFF" + column)) {
            return trimToNull(record.get("\uFEFF" + column));
        }
        return null;
    }

    private String normalizeHeader(String column) {
        return column == null ? "" : column.replace("\uFEFF", "").trim();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        for (DateTimeFormatter formatter : DATE_FORMATS) {
            try {
                return LocalDate.parse(trimmed, formatter);
            } catch (DateTimeParseException ignored) {
                // try next format
            }
        }
        throw new IllegalArgumentException("Ngày không hợp lệ: " + value + " (dùng yyyy-MM-dd hoặc dd/MM/yyyy)");
    }

    private String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMAT) : "";
    }

    private String refCode(AssetCategoryDTO dto) {
        return dto != null ? dto.getCode() : "";
    }

    private String refCode(DepartmentDTO dto) {
        return dto != null ? dto.getCode() : "";
    }

    private String refCode(LocationDTO dto) {
        return dto != null ? dto.getCode() : "";
    }

    private String refCode(SupplierDTO dto) {
        return dto != null ? dto.getCode() : "";
    }

    private String refCode(ManufacturerDTO dto) {
        return dto != null ? dto.getCode() : "";
    }

    private String refCode(CountryOfOriginDTO dto) {
        return dto != null ? dto.getCode() : "";
    }
}
