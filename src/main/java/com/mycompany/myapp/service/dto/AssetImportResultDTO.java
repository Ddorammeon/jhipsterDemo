package com.mycompany.myapp.service.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class AssetImportResultDTO implements Serializable {

    private int successCount;
    private int errorCount;
    private List<String> errors = new ArrayList<>();

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(int errorCount) {
        this.errorCount = errorCount;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}
