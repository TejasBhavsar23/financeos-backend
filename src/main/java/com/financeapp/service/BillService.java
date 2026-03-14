package com.financeapp.service;

import com.financeapp.dto.DTOs.*;
import com.financeapp.entity.Bill;
import com.financeapp.entity.User;
import com.financeapp.exception.AppException;
import com.financeapp.repository.BillRepository;
import com.financeapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BillService {

    private final BillRepository billRepository;
    private final UserRepository userRepository;

    public BillService(BillRepository billRepository, UserRepository userRepository) {
        this.billRepository = billRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BillDTO createBill(Long userId, BillRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", 404));
        Bill bill = Bill.builder()
                .user(user)
                .billName(request.getBillName())
                .amount(request.getAmount())
                .dueDate(request.getDueDate())
                .recurring(request.getRecurring() != null ? request.getRecurring() : false)
                .recurringType(request.getRecurringType())
                .category(request.getCategory() != null ? request.getCategory() : Bill.BillCategory.OTHER)
                .notes(request.getNotes())
                .isPaid(false)
                .build();
        return toDTO(billRepository.save(bill));
    }

    @Transactional
    public BillDTO updateBill(Long userId, Long billId, BillRequest request) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new AppException("Bill not found", 404));
        if (!bill.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        bill.setBillName(request.getBillName());
        bill.setAmount(request.getAmount());
        bill.setDueDate(request.getDueDate());
        if (request.getRecurring() != null) bill.setRecurring(request.getRecurring());
        bill.setRecurringType(request.getRecurringType());
        if (request.getCategory() != null) bill.setCategory(request.getCategory());
        bill.setNotes(request.getNotes());
        return toDTO(billRepository.save(bill));
    }

    @Transactional
    public BillDTO markAsPaid(Long userId, Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new AppException("Bill not found", 404));
        if (!bill.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        bill.setIsPaid(true);

        if (Boolean.TRUE.equals(bill.getRecurring()) && bill.getRecurringType() != null) {
            LocalDate nextDue = calculateNextDueDate(bill.getDueDate(), bill.getRecurringType());
            Bill nextBill = Bill.builder()
                    .user(bill.getUser())
                    .billName(bill.getBillName())
                    .amount(bill.getAmount())
                    .dueDate(nextDue)
                    .recurring(true)
                    .recurringType(bill.getRecurringType())
                    .category(bill.getCategory())
                    .notes(bill.getNotes())
                    .isPaid(false)
                    .build();
            billRepository.save(nextBill);
        }
        return toDTO(billRepository.save(bill));
    }

    @Transactional
    public void deleteBill(Long userId, Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new AppException("Bill not found", 404));
        if (!bill.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        billRepository.delete(bill);
    }

    public List<BillDTO> getAllBills(Long userId) {
        return billRepository.findByUserIdOrderByDueDateAsc(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<BillDTO> getUpcomingBills(Long userId, int days) {
        LocalDate today = LocalDate.now();
        return billRepository.findUpcomingBills(userId, today, today.plusDays(days))
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<BillDTO> getOverdueBills(Long userId) {
        return billRepository.findOverdueBills(userId, LocalDate.now())
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private LocalDate calculateNextDueDate(LocalDate current, Bill.RecurringType type) {
        switch (type) {
            case WEEKLY: return current.plusWeeks(1);
            case MONTHLY: return current.plusMonths(1);
            case QUARTERLY: return current.plusMonths(3);
            case YEARLY: return current.plusYears(1);
            default: return current.plusMonths(1);
        }
    }

    public BillDTO toDTO(Bill b) {
        LocalDate today = LocalDate.now();
        long daysUntilDue = ChronoUnit.DAYS.between(today, b.getDueDate());
        BillDTO dto = new BillDTO();
        dto.setId(b.getId());
        dto.setBillName(b.getBillName());
        dto.setAmount(b.getAmount());
        dto.setDueDate(b.getDueDate());
        dto.setRecurring(b.getRecurring());
        dto.setRecurringType(b.getRecurringType());
        dto.setIsPaid(b.getIsPaid());
        dto.setCategory(b.getCategory());
        dto.setNotes(b.getNotes());
        dto.setIsOverdue(!b.getIsPaid() && b.getDueDate().isBefore(today));
        dto.setDaysUntilDue(daysUntilDue);
        return dto;
    }
}
