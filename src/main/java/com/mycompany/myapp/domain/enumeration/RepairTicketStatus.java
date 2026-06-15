package com.mycompany.myapp.domain.enumeration;

/**
 * Trạng thái phiếu sửa chữa tài sản.
 */
public enum RepairTicketStatus {
    /** Tạo phiếu sửa chữa */
    CREATED,
    /** Đơn vị quản lý tiếp nhận kiểm tra */
    RECEIVED,
    /** Chờ Tài chính - Kế toán duyệt thay thế */
    PENDING_FINANCE,
    /** TCKT từ chối */
    FINANCE_REJECTED,
    /** Đang sửa chữa / thay thế */
    IN_REPAIR,
    /** Hoàn thành sửa chữa */
    REPAIR_COMPLETED,
    /** Chuyển đơn vị sử dụng nghiệm thu */
    PENDING_ACCEPTANCE,
    /** Nghiệm thu không đạt - trả lại sửa */
    ACCEPTANCE_FAILED,
    /** Kết thúc phiếu */
    COMPLETED,
    /** Báo hủy - không sửa được */
    CANCELLED,
}
