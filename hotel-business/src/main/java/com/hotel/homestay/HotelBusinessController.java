package com.hotel.homestay;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.common.core.controller.BaseController;
import com.hotel.common.core.domain.AjaxResult;
import com.hotel.common.exception.ServiceException;
import com.hotel.common.utils.StringUtils;

import org.springframework.security.access.prepost.PreAuthorize;

/**
 * 酒店业务统一接口。
 * <p>采用外观模式将房务、订单、库存、POS 和清洁操作统一暴露给后台，便于前端复用酒店管理系统请求封装。</p>
 */
@Validated
@RestController
@RequestMapping
public class HotelBusinessController extends BaseController {
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final String ORDER_PENDING = "pending";
    private static final String ORDER_CONFIRMED = "confirmed";
    private static final String ORDER_CHECKED_IN = "checked_in";
    private static final String ORDER_CHECKED_OUT = "checked_out";
    private static final String ORDER_CANCELLED = "cancelled";

    private final JdbcTemplate jdbcTemplate;

    public HotelBusinessController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/roomType/page")
    @PreAuthorize("@ss.hasPermi('homestay:room:list')")
    public AjaxResult roomTypePage(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Integer status) {
        StringBuilder where = new StringBuilder(" where deleted=0 ");
        if (StringUtils.isNotEmpty(keyword)) {
            where.append(" and name like ? ");
        }
        if (status != null) {
            where.append(" and status=? ");
        }
        List<Map<String, Object>> rows = queryPage("select id,name,description,base_price basePrice,weekend_price weekendPrice,holiday_price holidayPrice,max_guests maxGuests,bed_count bedCount,bed_type bedType,area,facilities,images,status,sort_order sortOrder from hm_room_type" + where + " order by sort_order,id", page, size, keyword, status);
        return table(rows, count("select count(*) from hm_room_type" + where, keyword, status));
    }

    @GetMapping("/roomType/available")
    @PreAuthorize("@ss.hasPermi('homestay:room:list')")
    public AjaxResult availableRoomTypes() {
        return success(jdbcTemplate.queryForList("select id,name,description,base_price basePrice,weekend_price weekendPrice,holiday_price holidayPrice,max_guests maxGuests,bed_count bedCount,bed_type bedType,area,facilities,images,status,sort_order sortOrder from hm_room_type where deleted=0 and status=1 order by sort_order,id"));
    }

    @GetMapping("/roomType/search")
    @PreAuthorize("@ss.hasPermi('homestay:room:list')")
    public AjaxResult searchRoomTypes() {
        return availableRoomTypes();
    }

    @GetMapping("/roomType/{id}")
    @PreAuthorize("@ss.hasPermi('homestay:room:list')")
    public AjaxResult roomType(@PathVariable long id) {
        return success(one("select id,name,description,base_price basePrice,weekend_price weekendPrice,holiday_price holidayPrice,max_guests maxGuests,bed_count bedCount,bed_type bedType,area,facilities,images,status,sort_order sortOrder from hm_room_type where id=? and deleted=0", id));
    }

    @PostMapping("/roomType")
    @PreAuthorize("@ss.hasPermi('homestay:room:add')")
    public AjaxResult addRoomType(@Valid @RequestBody RoomTypeRequest request) {
        jdbcTemplate.update("insert into hm_room_type(name,description,base_price,weekend_price,holiday_price,max_guests,bed_count,bed_type,area,facilities,images,status,sort_order,deleted) values(?,?,?,?,?,?,?,?,?,?,?,?,?,0)", request.name(), request.description(), request.basePrice(), request.weekendPrice(), request.holidayPrice(), request.maxGuests(), request.bedCount(), request.bedType(), request.area(), request.facilities(), request.images(), request.statusOrDefault(), request.sortOrderOrDefault());
        return success();
    }

    @PutMapping("/roomType")
    @PreAuthorize("@ss.hasPermi('homestay:room:edit')")
    public AjaxResult updateRoomType(@Valid @RequestBody RoomTypeRequest request) {
        requireId(request.id());
        jdbcTemplate.update("update hm_room_type set name=?,description=?,base_price=?,weekend_price=?,holiday_price=?,max_guests=?,bed_count=?,bed_type=?,area=?,facilities=?,images=?,status=?,sort_order=? where id=? and deleted=0", request.name(), request.description(), request.basePrice(), request.weekendPrice(), request.holidayPrice(), request.maxGuests(), request.bedCount(), request.bedType(), request.area(), request.facilities(), request.images(), request.statusOrDefault(), request.sortOrderOrDefault(), request.id());
        return success();
    }

    @DeleteMapping("/roomType/{id}")
    @PreAuthorize("@ss.hasPermi('homestay:room:remove')")
    public AjaxResult deleteRoomType(@PathVariable long id) {
        jdbcTemplate.update("update hm_room_type set deleted=1 where id=?", id);
        return success();
    }

    @GetMapping("/room/page")
    @PreAuthorize("@ss.hasPermi('homestay:room:list')")
    public AjaxResult roomPage(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) Long roomTypeId,
                                  @RequestParam(required = false) String status) {
        StringBuilder where = new StringBuilder(" where r.deleted=0 ");
        if (StringUtils.isNotEmpty(keyword)) where.append(" and r.room_number like ? ");
        if (roomTypeId != null) where.append(" and r.room_type_id=? ");
        if (StringUtils.isNotEmpty(status)) where.append(" and r.status=? ");
        String select = "select r.id,r.room_number roomNumber,r.room_type_id roomTypeId,r.floor,r.status,r.clean_status cleanStatus,r.remark,t.id roomType_id,t.name roomType_name,t.base_price roomType_basePrice from hm_room r join hm_room_type t on t.id=r.room_type_id" + where + " order by r.floor,r.room_number";
        List<Map<String, Object>> rows = queryPage(select, page, size, keyword, roomTypeId, status);
        rows.forEach(this::nestRoomType);
        return table(rows, count("select count(*) from hm_room r" + where, keyword, roomTypeId, status));
    }

    @GetMapping("/room/list")
    @PreAuthorize("@ss.hasPermi('homestay:room:list')")
    public AjaxResult allRooms() {
        return success(jdbcTemplate.queryForList("select r.id,r.room_number roomNumber,r.room_type_id roomTypeId,r.floor,r.status,r.clean_status cleanStatus,r.remark,t.name roomTypeName,t.base_price basePrice from hm_room r join hm_room_type t on t.id=r.room_type_id where r.deleted=0 order by r.floor,r.room_number"));
    }

    @GetMapping("/room/statistics")
    @PreAuthorize("@ss.hasPermi('homestay:room:list')")
    public AjaxResult roomStatistics() {
        return success(jdbcTemplate.queryForList("select status,count(*) value from hm_room where deleted=0 group by status order by status"));
    }

    @PostMapping("/room")
    @PreAuthorize("@ss.hasPermi('homestay:room:add')")
    public AjaxResult addRoom(@Valid @RequestBody RoomRequest request) {
        jdbcTemplate.update("insert into hm_room(room_number,room_type_id,floor,status,clean_status,remark,deleted) values(?,?,?,'available','clean',?,0)", request.roomNumber(), request.roomTypeId(), request.floor(), request.remark());
        return success();
    }

    @PutMapping("/room")
    @PreAuthorize("@ss.hasPermi('homestay:room:edit')")
    public AjaxResult updateRoom(@Valid @RequestBody RoomRequest request) {
        requireId(request.id());
        jdbcTemplate.update("update hm_room set room_number=?,room_type_id=?,floor=?,status=?,clean_status=?,remark=? where id=? and deleted=0", request.roomNumber(), request.roomTypeId(), request.floor(), defaultValue(request.status(), "available"), defaultValue(request.cleanStatus(), "clean"), request.remark(), request.id());
        return success();
    }

    @DeleteMapping("/room/{id}")
    @PreAuthorize("@ss.hasPermi('homestay:room:remove')")
    public AjaxResult deleteRoom(@PathVariable long id) {
        jdbcTemplate.update("update hm_room set deleted=1 where id=?", id);
        return success();
    }

    @PutMapping("/room/{id}/status")
    @PreAuthorize("@ss.hasPermi('homestay:room:edit')")
    public AjaxResult changeRoomStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        jdbcTemplate.update("update hm_room set status=? where id=? and deleted=0", requireText(request.status(), "房间状态不能为空"), id);
        return success();
    }

    @PutMapping("/room/{id}/clean-status")
    @PreAuthorize("@ss.hasPermi('homestay:room:edit')")
    public AjaxResult changeCleanStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        jdbcTemplate.update("update hm_room set clean_status=? where id=? and deleted=0", requireText(request.status(), "清洁状态不能为空"), id);
        return success();
    }

    @GetMapping("/order/{id}")
    @PreAuthorize("@ss.hasPermi('homestay:order:list')")
    public AjaxResult orderDetail(@PathVariable long id) {
        return success(one("select o.id,o.order_no orderNo,o.guest_name guestName,o.guest_phone guestPhone,o.guest_id_card guestIdCard,o.room_id roomId,o.room_type_id roomTypeId,o.check_in_date checkInDate,o.check_out_date checkOutDate,o.actual_check_out_date actualCheckOutDate,o.nights,o.guest_count guestCount,o.room_price roomPrice,o.total_price totalPrice,o.checkout_room_fee checkoutRoomFee,o.checkout_total checkoutTotal,o.deposit,o.paid_amount paidAmount,o.extra_charges extraCharges,coalesce((select sum(p.amount) from hm_payment_record p where p.order_id=o.id and p.payment_type='refund'),0) refundedAmount,coalesce((select sum(p.amount) from hm_payment_record p where p.order_id=o.id and p.payment_type='final_payment'),0) supplementedAmount,o.status,o.remark,o.check_in_time checkInTime,o.check_out_time checkOutTime from hm_order o where o.id=?", id));
    }

    @GetMapping("/order/page")
    @PreAuthorize("@ss.hasPermi('homestay:order:list')")
    public AjaxResult orderPage(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String status) {
        StringBuilder where = new StringBuilder(" where 1=1 ");
        if (StringUtils.isNotEmpty(keyword)) where.append(" and (order_no like ? or guest_name like ? or guest_phone like ?) ");
        if (StringUtils.isNotEmpty(status)) where.append(" and status=? ");
        String select = "select o.id,o.order_no orderNo,o.guest_name guestName,o.guest_phone guestPhone,o.guest_id_card guestIdCard,o.room_id roomId,o.room_type_id roomTypeId,o.check_in_date checkInDate,o.check_out_date checkOutDate,o.actual_check_out_date actualCheckOutDate,o.nights,o.guest_count guestCount,o.room_price roomPrice,o.total_price totalPrice,o.checkout_room_fee checkoutRoomFee,o.checkout_total checkoutTotal,o.deposit,o.total_price paidAmount,o.extra_charges extraCharges,o.refunded_amount refundedAmount,o.supplemented_amount supplementedAmount,o.status,o.remark,o.check_in_time checkInTime,o.check_out_time checkOutTime from hm_order o" + where + " order by o.id desc";
        List<Map<String, Object>> rows = queryPage(select, page, size, keyword, keyword, keyword, status);
        return table(rows, count("select count(*) from hm_order" + where, keyword, keyword, keyword, status));
    }

    @PostMapping("/order")
    @PreAuthorize("@ss.hasPermi('homestay:order:add')")
    @Transactional
    public AjaxResult createOrder(@Valid @RequestBody OrderRequest request) {
        validateDates(request.checkInDate(), request.checkOutDate());
        Map<String, Object> type = one("select id,base_price basePrice,max_guests maxGuests from hm_room_type where id=? and status=1 and deleted=0", request.roomTypeId());
        if (type.isEmpty()) throw new ServiceException("房型不存在或已下架");
        if (!isAvailable(request.roomTypeId(), request.checkInDate(), request.checkOutDate())) {
            throw new ServiceException("该日期区间无可售房源");
        }
        int nights = (int) ChronoUnit.DAYS.between(request.checkInDate(), request.checkOutDate());
        if (request.guestCount() > number(type.get("maxGuests"))) throw new ServiceException("入住人数超过房型上限");
        BigDecimal price = decimal(type.get("basePrice"));
        BigDecimal total = price.multiply(BigDecimal.valueOf(nights));
        BigDecimal deposit = request.deposit() == null
                ? total.multiply(new BigDecimal("0.30"))
                : request.deposit();
        validateDeposit(deposit, total);
        String orderNo = "HT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        jdbcTemplate.update("insert into hm_order(order_no,guest_id,room_type_id,check_in_date,check_out_date,nights,guest_count,room_price,total_price,deposit,paid_amount,extra_charges,status,guest_name,guest_phone,guest_id_card,remark) values(?,?,?,?,?,?,?,?,?,?,0,0,?,?,?,?,?)", orderNo, null, request.roomTypeId(), request.checkInDate(), request.checkOutDate(), nights, request.guestCount(), price, total, deposit, ORDER_PENDING, request.guestName(), request.guestPhone(), request.guestIdCard(), request.remark());
        return success(one("select id,order_no orderNo,total_price totalPrice,deposit,status from hm_order where order_no=?", orderNo));
    }

    @PutMapping("/order")
    @PreAuthorize("@ss.hasPermi('homestay:order:edit')")
    @Transactional
    public AjaxResult updateOrder(@Valid @RequestBody OrderUpdateRequest request) {
        long id = requireId(request.id());
        Map<String, Object> current = order(id);
        String status = String.valueOf(current.get("status"));
        if (!ORDER_PENDING.equals(status) && !ORDER_CONFIRMED.equals(status)) {
            throw new ServiceException("当前订单状态不允许修改");
        }
        validateDates(request.checkInDate(), request.checkOutDate());
        Map<String, Object> type = one("select id,base_price basePrice,max_guests maxGuests from hm_room_type where id=? and status=1 and deleted=0", request.roomTypeId());
        if (type.isEmpty()) throw new ServiceException("房型不存在或已下架");
        if (!isAvailable(request.roomTypeId(), request.checkInDate(), request.checkOutDate(), id)) {
            throw new ServiceException("该日期区间无可售房源");
        }
        if (request.guestCount() > number(type.get("maxGuests"))) throw new ServiceException("入住人数超过房型上限");
        int nights = (int) ChronoUnit.DAYS.between(request.checkInDate(), request.checkOutDate());
        BigDecimal price = decimal(type.get("basePrice"));
        BigDecimal total = price.multiply(BigDecimal.valueOf(nights));
        validateDeposit(request.deposit(), total);
        jdbcTemplate.update(
                "update hm_order set room_type_id=?,check_in_date=?,check_out_date=?,nights=?,guest_count=?,room_price=?,total_price=?,deposit=?,guest_name=?,guest_phone=?,guest_id_card=?,remark=? where id=?",
                request.roomTypeId(), request.checkInDate(), request.checkOutDate(), nights, request.guestCount(),
                price, total, request.deposit(), request.guestName(), request.guestPhone(),
                request.guestIdCard(), request.remark(), id);
        return success();
    }

    @PutMapping("/order/{id}/confirm")
    @PreAuthorize("@ss.hasPermi('homestay:order:confirm')")
    @Transactional
    public AjaxResult confirmOrder(@PathVariable long id) {
        transitionOrder(id, ORDER_PENDING, ORDER_CONFIRMED);
        return success();
    }

    @PutMapping("/order/{id}/cancel")
    @PreAuthorize("@ss.hasPermi('homestay:order:cancel')")
    @Transactional
    public AjaxResult cancelOrder(@PathVariable long id) {
        Map<String, Object> order = order(id);
        String status = String.valueOf(order.get("status"));
        if (!ORDER_PENDING.equals(status) && !ORDER_CONFIRMED.equals(status)) throw new ServiceException("当前订单状态不能取消");
        jdbcTemplate.update("update hm_order set status=? where id=?", ORDER_CANCELLED, id);
        return success();
    }

    @PutMapping("/order/{id}/checkin")
    @PreAuthorize("@ss.hasPermi('homestay:order:checkin')")
    @Transactional
    public AjaxResult checkIn(@PathVariable long id, @RequestBody RoomIdRequest request) {
        Map<String, Object> order = order(id);
        if (!ORDER_CONFIRMED.equals(String.valueOf(order.get("status")))) throw new ServiceException("仅已确认订单可以办理入住");
        Map<String, Object> room = one("select id,status,clean_status,room_type_id from hm_room where id=? and deleted=0", request.roomId());
        if (room.isEmpty()) throw new ServiceException("房间不可入住");
        if (!Objects.equals(String.valueOf(room.get("room_type_id")), String.valueOf(order.get("roomTypeId")))) {
            throw new ServiceException("所选房间与订单预订房型不一致");
        }
        if (!"available".equals(room.get("status")) || !"clean".equals(room.get("clean_status"))) throw new ServiceException("房间不可入住");
        jdbcTemplate.update("update hm_order set status=?,room_id=?,check_in_time=now(),paid_amount=total_price where id=?", ORDER_CHECKED_IN, request.roomId(), id);
        jdbcTemplate.update("update hm_room set status='occupied' where id=?", request.roomId());
        return success();
    }

    @PutMapping("/order/{id}/checkout")
    @PreAuthorize("@ss.hasPermi('homestay:order:checkout')")
    @Transactional
    public AjaxResult checkOut(@PathVariable long id, @Valid @RequestBody CheckoutRequest request) {
        Map<String, Object> order = order(id);
        if (!ORDER_CHECKED_IN.equals(String.valueOf(order.get("status")))) throw new ServiceException("仅已入住订单可以退房");
        LocalDate checkInDate = localDate(order.get("checkInDate"));
        validateDates(checkInDate, request.checkOutDate());
        int nights = Math.toIntExact(ChronoUnit.DAYS.between(checkInDate, request.checkOutDate()));
        BigDecimal originalOrderPrice = decimal(order.get("totalPrice"));
        BigDecimal roomFee = decimal(order.get("roomPrice")).multiply(BigDecimal.valueOf(nights));
        BigDecimal extraCharges = decimal(order.get("extraCharges"));
        BigDecimal checkoutTotal = roomFee.add(extraCharges);
        BigDecimal deposit = decimal(order.get("deposit"));
        BigDecimal difference = checkoutTotal.subtract(originalOrderPrice).subtract(deposit);

        jdbcTemplate.update(
                "update hm_order set status=?,actual_check_out_date=?,nights=?,checkout_room_fee=?,checkout_total=?,paid_amount=?,refunded_amount=?,supplemented_amount=?,check_out_time=now() where id=?",
                ORDER_CHECKED_OUT, request.checkOutDate(), nights, roomFee, checkoutTotal, originalOrderPrice,
                difference.compareTo(BigDecimal.ZERO) < 0 ? difference.abs() : BigDecimal.ZERO,
                difference.compareTo(BigDecimal.ZERO) > 0 ? difference : BigDecimal.ZERO, id);
        Object roomId = order.get("roomId");
        if (roomId != null) {
            jdbcTemplate.update("update hm_room set status='available',clean_status='dirty' where id=?", roomId);
            // 退房后自动生成退房清洁任务
            Map<String, Object> room = one("select room_number roomNumber from hm_room where id=?", number(roomId));
            jdbcTemplate.update("insert into hm_cleaning_task(room_id,room_number,task_type,status) values(?,?,'checkout','pending')", roomId, room.get("roomNumber"));
        }
        // 金额仅记入系统结算台账，不代表真实收款或退款。
        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            jdbcTemplate.update(
                    "insert into hm_payment_record(order_id,amount,payment_type,payment_method,status) values(?,?,'final_payment','manual','recorded')",
                    id, difference);
        } else if (difference.compareTo(BigDecimal.ZERO) < 0) {
            jdbcTemplate.update(
                    "insert into hm_payment_record(order_id,amount,payment_type,payment_method,status) values(?,?,'refund','manual','recorded')",
                    id, difference.abs());
        }
        return success();
    }

    @GetMapping("/order/today-checkin")
    @PreAuthorize("@ss.hasPermi('homestay:order:list')")
    public AjaxResult todayCheckIn() {
        return success(jdbcTemplate.queryForList("select o.id,o.order_no orderNo,o.guest_name guestName,o.guest_phone guestPhone,o.room_id roomId,o.room_type_id roomTypeId,t.name roomTypeName,o.check_in_date checkInDate,o.check_out_date checkOutDate,o.nights,o.guest_count guestCount,o.room_price roomPrice,o.total_price totalPrice,o.deposit,o.paid_amount paidAmount,o.status from hm_order o left join hm_room_type t on t.id=o.room_type_id where o.check_in_date=current_date() and o.status in ('confirmed','pending') order by o.check_in_date,o.id"));
    }

    @GetMapping("/order/today-checkout")
    @PreAuthorize("@ss.hasPermi('homestay:order:list')")
    public AjaxResult todayCheckOut() {
        return success(jdbcTemplate.queryForList("select o.id,o.order_no orderNo,o.guest_name guestName,o.guest_phone guestPhone,o.room_id roomId,o.room_type_id roomTypeId,o.check_in_date checkInDate,o.check_out_date checkOutDate,o.actual_check_out_date actualCheckOutDate,o.nights,o.guest_count guestCount,o.room_price roomPrice,o.total_price roomFee,o.checkout_room_fee checkoutRoomFee,o.checkout_total checkoutTotal,o.deposit,o.total_price paidAmount,o.extra_charges extraCharges,o.refunded_amount refundedAmount,o.supplemented_amount supplementedAmount,o.status from hm_order o where o.status='checked_in' order by o.check_in_date,o.id"));
    }

    @GetMapping("/inventory/page")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:list')")
    public AjaxResult inventoryPage(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String category) {
        StringBuilder where = new StringBuilder(" where deleted=0 ");
        if (StringUtils.isNotEmpty(keyword)) where.append(" and name like ? ");
        if (StringUtils.isNotEmpty(category)) where.append(" and category=? ");
        String select = "select id,name,category,unit,quantity,min_stock minStock,price,description,status from hm_inventory_item" + where + " order by id desc";
        List<Map<String, Object>> rows = queryPage(select, page, size, keyword, category);
        return table(rows, count("select count(*) from hm_inventory_item" + where, keyword, category));
    }

    @GetMapping("/inventory/list")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:list')")
    public AjaxResult inventoryList() {
        return success(jdbcTemplate.queryForList("select id,name,category,unit,quantity,min_stock minStock,price,description,status from hm_inventory_item where deleted=0 order by name"));
    }

    @GetMapping("/inventory/low-stock")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:list')")
    public AjaxResult lowStock() {
        return success(jdbcTemplate.queryForList("select id,name,category,unit,quantity,min_stock minStock,price from hm_inventory_item where deleted=0 and quantity<=min_stock order by quantity"));
    }

    @GetMapping("/inventory/record/page")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:list')")
    public AjaxResult inventoryRecordPage(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) Long itemId,
                                          @RequestParam(required = false) String type) {
        StringBuilder where = new StringBuilder(" where 1=1 ");
        if (itemId != null) where.append(" and item_id=? ");
        if (StringUtils.isNotEmpty(type)) where.append(" and type=? ");
        List<Map<String, Object>> rows = queryPage("select id,item_id itemId,type,quantity,before_quantity beforeQuantity,after_quantity afterQuantity,room_id roomId,order_id orderId,remark,create_time createTime from hm_inventory_record" + where + " order by id desc", page, size, itemId, type);
        return table(rows, count("select count(*) from hm_inventory_record" + where, itemId, type));
    }

    @PostMapping("/inventory")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:add')")
    public AjaxResult addInventory(@Valid @RequestBody InventoryRequest request) {
        jdbcTemplate.update("insert into hm_inventory_item(name,category,unit,quantity,min_stock,price,description,status,deleted) values(?,?,?,?,?,?,?,1,0)", request.name(), request.category(), request.unit(), request.quantityOrDefault(), request.minStockOrDefault(), request.priceOrDefault(), request.description());
        return success();
    }

    @PutMapping("/inventory")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:edit')")
    public AjaxResult updateInventory(@RequestBody InventoryUpdateRequest request) {
        requireId(request.id());
        jdbcTemplate.update("update hm_inventory_item set name=?,category=?,unit=?,min_stock=?,price=?,description=?,status=? where id=? and deleted=0", request.name(), request.category(), request.unit(), request.minStockOrDefault(), request.priceOrDefault(), request.description(), request.statusOrDefault(), request.id());
        return success();
    }

    @DeleteMapping("/inventory/{id}")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:remove')")
    public AjaxResult deleteInventory(@PathVariable long id) {
        jdbcTemplate.update("update hm_inventory_item set deleted=1 where id=?", id);
        return success();
    }

    @PutMapping("/inventory/{id}/stock-in")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:stockIn')")
    @Transactional
    public AjaxResult stockIn(@PathVariable long id, @RequestBody QuantityRequest request) {
        adjustStock(id, request.quantity(), "in", request.remark());
        return success();
    }

    @PostMapping("/inventory/stock-in")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:stockIn')")
    @Transactional
    public AjaxResult stockInCompat(@RequestBody StockRequest request) {
        adjustStock(requireId(request.itemId()), request.quantity(), "in", request.remark());
        return success();
    }

    @PostMapping("/inventory/stock-out")
    @PreAuthorize("@ss.hasPermi('homestay:inventory:stockOut')")
    @Transactional
    public AjaxResult stockOut(@RequestBody StockRequest request) {
        adjustStock(requireId(request.itemId()), request.quantity(), "out", request.remark());
        return success();
    }

    @GetMapping("/pos/page")
    @PreAuthorize("@ss.hasPermi('homestay:pos:list')")
    public AjaxResult posPage(@RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(required = false) String orderNo) {
        StringBuilder where = new StringBuilder(" where 1=1 ");
        if (StringUtils.isNotEmpty(orderNo)) where.append(" and order_no like ? ");
        List<Map<String, Object>> rows = queryPage("select id,order_id orderId,order_no orderNo,item_name itemName,quantity,unit_price unitPrice,total_price totalPrice,payment_method paymentMethod,remark,create_time createTime from hm_pos_record" + where + " order by id desc", page, size, orderNo);
        return table(rows, count("select count(*) from hm_pos_record" + where, orderNo));
    }

    @PostMapping("/pos")
    @PreAuthorize("@ss.hasPermi('homestay:pos:add')")
    @Transactional
    public AjaxResult addPos(@Valid @RequestBody PosRequest request) {
        Map<String, Object> order = order(request.orderId());
        BigDecimal total = request.unitPrice().multiply(BigDecimal.valueOf(request.quantity()));
        jdbcTemplate.update("insert into hm_pos_record(order_id,order_no,item_name,quantity,unit_price,total_price,payment_method,remark) values(?,?,?,?,?,?,?,?)", request.orderId(), order.get("orderNo"), request.itemName(), request.quantity(), request.unitPrice(), total, defaultValue(request.paymentMethod(), "cash"), request.remark());
        // 房内消费回写订单，退房结算时一并结算
        jdbcTemplate.update("update hm_order set extra_charges=extra_charges+? where id=?", total, request.orderId());
        return success();
    }

    @GetMapping("/pos/order/{orderId}")
    @PreAuthorize("@ss.hasPermi('homestay:pos:list')")
    public AjaxResult orderPos(@PathVariable long orderId) {
        return success(jdbcTemplate.queryForList("select id,order_id orderId,order_no orderNo,item_name itemName,quantity,unit_price unitPrice,total_price totalPrice,payment_method paymentMethod,remark,create_time createTime from hm_pos_record where order_id=? order by id desc", orderId));
    }

    @GetMapping("/cleaning/page")
    @PreAuthorize("@ss.hasPermi('homestay:cleaning:list')")
    public AjaxResult cleaningPage(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) String status) {
        StringBuilder where = new StringBuilder(" where 1=1 ");
        if (StringUtils.isNotEmpty(status)) where.append(" and status=? ");
        List<Map<String, Object>> rows = queryPage("select id,room_id roomId,room_number roomNumber,task_type taskType,status,assignee_id assigneeId,assignee_name assigneeName,assign_time assignTime,start_time startTime,finish_time finishTime,remark,create_time createTime from hm_cleaning_task" + where + " order by id desc", page, size, status);
        return table(rows, count("select count(*) from hm_cleaning_task" + where, status));
    }

    @PostMapping("/cleaning")
    @PreAuthorize("@ss.hasPermi('homestay:cleaning:add')")
    public AjaxResult addCleaning(@Valid @RequestBody CleaningRequest request) {
        Map<String, Object> room = one("select room_number roomNumber from hm_room where id=? and deleted=0", request.roomId());
        if (room.isEmpty()) throw new ServiceException("房间不存在");
        jdbcTemplate.update("insert into hm_cleaning_task(room_id,room_number,task_type,status,remark) values(?,?,?,'pending',?)", request.roomId(), room.get("roomNumber"), defaultValue(request.taskType(), "daily"), request.remark());
        return success();
    }

    @GetMapping("/cleaning/pending")
    @PreAuthorize("@ss.hasPermi('homestay:cleaning:list')")
    public AjaxResult pendingCleaning() {
        return success(jdbcTemplate.queryForList("select id,room_id roomId,room_number roomNumber,task_type taskType,status,assignee_id assigneeId,assignee_name assigneeName,assign_time assignTime,start_time startTime,finish_time finishTime,remark from hm_cleaning_task where status='pending' order by id"));
    }

    @PutMapping("/cleaning/{id}/assign")
    @PreAuthorize("@ss.hasPermi('homestay:cleaning:assign')")
    public AjaxResult assignCleaning(@PathVariable long id, @RequestBody AssignRequest request) {
        jdbcTemplate.update("update hm_cleaning_task set assignee_id=?,assignee_name=?,status='assigned',assign_time=now() where id=? and status='pending'", request.assigneeId(), request.assigneeName(), id);
        return success();
    }

    @PutMapping("/cleaning/{id}/start")
    @PreAuthorize("@ss.hasPermi('homestay:cleaning:operate')")
    public AjaxResult startCleaning(@PathVariable long id) {
        jdbcTemplate.update("update hm_cleaning_task set status='in_progress',start_time=now() where id=? and status='assigned'", id);
        return success();
    }

    @PutMapping("/cleaning/{id}/complete")
    @PreAuthorize("@ss.hasPermi('homestay:cleaning:operate')")
    @Transactional
    public AjaxResult completeCleaning(@PathVariable long id) {
        Map<String, Object> task = one("select room_id roomId,status from hm_cleaning_task where id=?", id);
        if (task.isEmpty() || !"in_progress".equals(task.get("status"))) throw new ServiceException("任务状态不允许完成");
        jdbcTemplate.update("update hm_cleaning_task set status='completed',finish_time=now() where id=?", id);
        jdbcTemplate.update("update hm_room set clean_status='clean' where id=?", task.get("roomId"));
        return success();
    }

    @GetMapping("/cleaning/my")
    @PreAuthorize("@ss.hasPermi('homestay:cleaning:list')")
    public AjaxResult myCleaning() {
        return pendingCleaning();
    }

    @GetMapping("/employee/page")
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    public AjaxResult employeePage(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "100") int size, @RequestParam(required = false) String role) {
        List<Map<String, Object>> rows = queryPage("select u.user_id id,u.nick_name realName,u.user_name userName,u.phonenumber phone,u.email,u.status,group_concat(distinct p.post_name order by p.post_sort separator '、') postName from sys_user u left join sys_user_post up on up.user_id=u.user_id left join sys_post p on p.post_id=up.post_id where u.del_flag='0' group by u.user_id,u.nick_name,u.user_name,u.phonenumber,u.email,u.status order by u.user_id", page, size);
        return table(rows, count("select count(*) from sys_user where del_flag='0'"));
    }

    @GetMapping("/statistics/summary")
    @PreAuthorize("@ss.hasPermi('homestay:statistics:view')")
    public AjaxResult statistics() {
        Map<String, Object> result = new HashMap<>();
        result.put("roomCount", jdbcTemplate.queryForObject("select count(*) from hm_room where deleted=0", Integer.class));
        result.put("occupiedCount", jdbcTemplate.queryForObject("select count(*) from hm_room where deleted=0 and status='occupied'", Integer.class));
        result.put("todayOrders", jdbcTemplate.queryForObject("select count(*) from hm_order where date(create_time)=current_date()", Integer.class));
        result.put("todayRevenue", jdbcTemplate.queryForObject("select coalesce(sum(total_price),0) from hm_order where date(create_time)=current_date() and status<>'cancelled'", BigDecimal.class));
        return success(result);
    }

    @GetMapping("/statistics/dashboard")
    @PreAuthorize("@ss.hasPermi('homestay:statistics:view')")
    public AjaxResult dashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("todayRevenue", jdbcTemplate.queryForObject("select coalesce(sum(total_price),0) from hm_order where date(create_time)=current_date() and status<>'cancelled'", BigDecimal.class));
        result.put("monthlyRevenue", jdbcTemplate.queryForObject("select coalesce(sum(total_price),0) from hm_order where date_format(create_time,'%Y-%m')=date_format(current_date(),'%Y-%m') and status<>'cancelled'", BigDecimal.class));
        result.put("todayOrders", jdbcTemplate.queryForObject("select count(*) from hm_order where date(create_time)=current_date()", Integer.class));
        result.put("currentGuests", jdbcTemplate.queryForObject("select count(*) from hm_order where status='checked_in'", Integer.class));
        result.put("roomStats", jdbcTemplate.queryForList("select status,count(*) count,case status when 'available' then '可用' when 'occupied' then '已入住' when 'reserved' then '已预订' when 'maintenance' then '维修中' else status end label from hm_room where deleted=0 group by status"));
        return success(result);
    }

    @GetMapping("/statistics/room-status")
    @PreAuthorize("@ss.hasPermi('homestay:statistics:view')")
    public AjaxResult roomStatus() {
        return success(jdbcTemplate.queryForList("select status,count(*) count,case status when 'available' then '可用' when 'occupied' then '已入住' when 'reserved' then '已预订' when 'maintenance' then '维修中' else status end label from hm_room where deleted=0 group by status"));
    }

    @GetMapping("/statistics/revenue-chart")
    @PreAuthorize("@ss.hasPermi('homestay:statistics:view')")
    public AjaxResult revenueChart(@RequestParam String startDate, @RequestParam String endDate) {
        return success(jdbcTemplate.queryForList("select date(create_time) date,coalesce(sum(total_price),0) revenue,count(*) count from hm_order where date(create_time) between ? and ? and status<>'cancelled' group by date(create_time) order by date(create_time)", startDate, endDate));
    }

    private void nestRoomType(Map<String, Object> row) {
        Map<String, Object> type = new HashMap<>();
        type.put("id", row.remove("roomType_id"));
        type.put("name", row.remove("roomType_name"));
        type.put("basePrice", row.remove("roomType_basePrice"));
        row.put("roomType", type);
    }

    private void adjustStock(long itemId, Integer quantity, String type, String remark) {
        if (quantity == null || quantity <= 0) throw new ServiceException("库存数量必须大于0");
        Map<String, Object> item = one("select quantity from hm_inventory_item where id=? and deleted=0 for update", itemId);
        if (item.isEmpty()) throw new ServiceException("库存物品不存在");
        int before = number(item.get("quantity"));
        int after = "in".equals(type) ? before + quantity : before - quantity;
        if (after < 0) throw new ServiceException("库存不足");
        jdbcTemplate.update("update hm_inventory_item set quantity=? where id=?", after, itemId);
        jdbcTemplate.update("insert into hm_inventory_record(item_id,type,quantity,before_quantity,after_quantity,remark) values(?,?,?,?,?,?)", itemId, type, quantity, before, after, remark);
    }

    private void transitionOrder(long id, String from, String to) {
        Map<String, Object> order = order(id);
        if (!from.equals(String.valueOf(order.get("status")))) throw new ServiceException("订单当前状态不允许此操作");
        jdbcTemplate.update("update hm_order set status=? where id=?", to, id);
    }

    private Map<String, Object> order(long id) {
        Map<String, Object> result = one("select id,order_no orderNo,room_id roomId,room_type_id roomTypeId,check_in_date checkInDate,room_price roomPrice,total_price totalPrice,deposit,paid_amount paidAmount,extra_charges extraCharges,status from hm_order where id=?", id);
        if (result.isEmpty()) throw new ServiceException("订单不存在");
        return result;
    }

    private List<Map<String, Object>> queryPage(String sql, int page, int size, Object... args) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String paged = sql + " limit " + ((safePage - 1) * safeSize) + "," + safeSize;
        return jdbcTemplate.queryForList(paged, activeArgs(args));
    }

    private long count(String sql, Object... args) {
        Number value = jdbcTemplate.queryForObject(sql, Number.class, activeArgs(args));
        return value == null ? 0 : value.longValue();
    }

    private static Object[] activeArgs(Object[] args) {
        return Arrays.stream(args).filter(Objects::nonNull).toArray();
    }

    private AjaxResult table(List<Map<String, Object>> rows, long total) {
        Map<String, Object> data = new HashMap<>();
        data.put("records", rows);
        data.put("total", total);
        return success(data);
    }

    private Map<String, Object> one(String sql, Object... args) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, args);
        return rows.isEmpty() ? new HashMap<>() : rows.get(0);
    }

    private static String requireText(String value, String message) {
        if (StringUtils.isEmpty(value)) throw new ServiceException(message);
        return value;
    }

    private static long requireId(Long value) {
        if (value == null || value <= 0) throw new ServiceException("ID不能为空");
        return value;
    }

    private static void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) throw new ServiceException("退房日期必须晚于入住日期");
    }

    private static LocalDate localDate(Object value) {
        if (value instanceof java.sql.Date date) return date.toLocalDate();
        if (value instanceof LocalDate date) return date;
        return LocalDate.parse(String.valueOf(value));
    }

    private boolean isAvailable(Long typeId, LocalDate in, LocalDate out) {
        // 区间内未取消的订单数与该房型客房总数比较
        Long booked = jdbcTemplate.queryForObject("select count(*) from hm_order where room_type_id=? and status<>'cancelled' and check_in_date<? and check_out_date>?", Long.class, typeId, out, in);
        Long total = jdbcTemplate.queryForObject("select count(*) from hm_room where room_type_id=? and deleted=0", Long.class, typeId);
        return total != null && booked < total;
    }

    private boolean isAvailable(Long typeId, LocalDate in, LocalDate out, long excludedOrderId) {
        Long booked = jdbcTemplate.queryForObject(
                "select count(*) from hm_order where room_type_id=? and status<>'cancelled' and check_in_date<? and check_out_date>? and id<>?",
                Long.class, typeId, out, in, excludedOrderId);
        Long total = jdbcTemplate.queryForObject(
                "select count(*) from hm_room where room_type_id=? and deleted=0", Long.class, typeId);
        return total != null && booked < total;
    }

    private static void validateDeposit(BigDecimal deposit, BigDecimal total) {
        if (deposit == null || deposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceException("押金不能小于0");
        }
        if (deposit.compareTo(total) > 0) throw new ServiceException("押金不能超过订单总价");
    }

    private static int number(Object value) { return value == null ? 0 : ((Number) value).intValue(); }
    private static BigDecimal decimal(Object value) { return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString()); }
    private static String defaultValue(String value, String fallback) { return StringUtils.isEmpty(value) ? fallback : value; }

    public record RoomTypeRequest(Long id, @NotBlank String name, String description, @NotNull @Positive BigDecimal basePrice, BigDecimal weekendPrice, BigDecimal holidayPrice, @NotNull @Positive Integer maxGuests, Integer bedCount, String bedType, BigDecimal area, String facilities, String images, Integer status, Integer sortOrder) {
        int statusOrDefault() { return status == null ? 1 : status; }
        int sortOrderOrDefault() { return sortOrder == null ? 0 : sortOrder; }
    }
    public record RoomRequest(Long id, @NotBlank String roomNumber, @NotNull Long roomTypeId, @NotNull @Positive Integer floor, String status, String cleanStatus, String remark) {}
    public record OrderRequest(@NotNull Long roomTypeId, @NotNull LocalDate checkInDate, @NotNull LocalDate checkOutDate, @NotNull @Positive Integer guestCount, @NotBlank String guestName, @NotBlank String guestPhone, String guestIdCard, @DecimalMin("0.0") BigDecimal deposit, String remark) {}
    public record OrderUpdateRequest(@NotNull Long id, @NotNull Long roomTypeId, @NotNull LocalDate checkInDate, @NotNull LocalDate checkOutDate, @NotNull @Positive Integer guestCount, @NotBlank String guestName, @NotBlank String guestPhone, String guestIdCard, @NotNull @DecimalMin("0.0") BigDecimal deposit, String remark) {}
    public record RoomIdRequest(@NotNull Long roomId) {}
    public record CheckoutRequest(@NotNull LocalDate checkOutDate) {}
    public record StatusRequest(String status) {}
    public record InventoryRequest(@NotBlank String name, String category, String unit, Integer quantity, Integer minStock, BigDecimal price, String description) {
        int quantityOrDefault() { return quantity == null ? 0 : quantity; }
        int minStockOrDefault() { return minStock == null ? 10 : minStock; }
        BigDecimal priceOrDefault() { return price == null ? BigDecimal.ZERO : price; }
    }
    public record InventoryUpdateRequest(Long id, @NotBlank String name, String category, String unit, Integer minStock, BigDecimal price, String description, Integer status) {
        int minStockOrDefault() { return minStock == null ? 10 : minStock; }
        BigDecimal priceOrDefault() { return price == null ? BigDecimal.ZERO : price; }
        int statusOrDefault() { return status == null ? 1 : status; }
    }
    public record QuantityRequest(@NotNull @Positive Integer quantity, String remark) {}
    public record StockRequest(Long itemId, @NotNull @Positive Integer quantity, Long roomId, Long orderId, String remark) {}
    public record PosRequest(@NotNull Long orderId, @NotBlank String itemName, @NotNull @Positive Integer quantity, @NotNull @Positive BigDecimal unitPrice, String paymentMethod, String remark) {}
    public record CleaningRequest(@NotNull Long roomId, String taskType, String remark) {}
    public record AssignRequest(@NotNull Long assigneeId, @NotBlank String assigneeName) {}
}
