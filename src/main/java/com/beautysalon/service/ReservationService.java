package com.beautysalon.service;

import com.beautysalon.common.PageResult;
import com.beautysalon.model.dto.ReservationAdminCreateRequest;
import com.beautysalon.model.dto.ReservationAdminResponse;
import com.beautysalon.model.dto.ReservationCancelResponse;
import com.beautysalon.model.dto.ReservationCreateRequest;
import com.beautysalon.model.dto.ReservationCreateResponse;
import com.beautysalon.model.dto.ReservationCustomerOption;
import com.beautysalon.model.dto.ReservationResponse;
import com.beautysalon.model.dto.ReservationServiceItemOption;
import com.beautysalon.model.dto.ReservationVerifyRequest;
import com.beautysalon.model.dto.ReservationVerifyResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * 预约服务
 */
public interface ReservationService {

    /**
     * 顾客创建预约
     *
     * <p>普通预约生成待支付预约单与定金流水；疗程预约免定金，直接确认。</p>
     */
    ReservationCreateResponse create(ReservationCreateRequest request);

    /**
     * 后台员工/管理员为顾客创建预约
     */
    ReservationCreateResponse createForCustomer(ReservationAdminCreateRequest request);

    /**
     * 代客创建预约时按手机号或姓名搜索顾客
     *
     * <p>关键字为空时返回最近注册的顾客；最多返回 20 条。</p>
     *
     * @param keyword 手机号或姓名关键字（可为空）
     */
    List<ReservationCustomerOption> searchCustomers(String keyword);

    /**
     * 代客创建预约时列出当前商户全部上架服务项目
     *
     * @param keyword 可选，按服务名称模糊匹配
     */
    List<ReservationServiceItemOption> searchServiceItems(String keyword);

    /**
     * 顾客分页查询自己的预约
     *
     * @param page   页码（从 1 开始）
     * @param size   每页条数
     * @param status 可选，预约状态精确筛选（不区分大小写）
     * @return 按预约时间倒序的分页结果
     */
    PageResult<ReservationResponse> mine(int page, int size, String status);

    /**
     * 顾客取消自己的预约
     *
     * <p>已支付定金的预约走模拟退款并置为 REFUNDED；未支付/免定金预约直接置为 CANCELLED。
     * 两种情况都会释放时段库存并写审计日志。</p>
     *
     * @param id 预约单 id
     * @return 取消结果（含是否退款及金额）
     */
    ReservationCancelResponse cancel(Long id);

    /**
     * 商户分页查询本商户预约单（核销单查询）
     *
     * @param page       页码（从 1 开始）
     * @param size       每页条数
     * @param status     可选，预约状态精确筛选（不区分大小写）
     * @param verifyCode 可选，核销码精确筛选
     * @param keyword    可选，模糊匹配预约号 / 核销码 / 顾客手机号 / 顾客昵称
     * @param startDate  可选，预约日期起（含）
     * @param endDate    可选，预约日期止（含）
     * @return 按预约时间倒序的分页结果
     */
    PageResult<ReservationAdminResponse> adminPage(int page, int size, String status,
                                                   String verifyCode, String keyword,
                                                   LocalDate startDate, LocalDate endDate);

    /**
     * 商户查看本商户预约单详情
     *
     * @param id 预约单 id
     */
    ReservationAdminResponse adminDetail(Long id);

    /**
     * 商户核销预约：CONFIRMED → COMPLETED
     *
     * <p>按核销码定位本商户的预约单，原子流转状态并记录核销人与核销时间。</p>
     *
     * @param request 核销请求（6 位核销码）
     * @return 核销结果
     */
    ReservationVerifyResponse verify(ReservationVerifyRequest request);
}
