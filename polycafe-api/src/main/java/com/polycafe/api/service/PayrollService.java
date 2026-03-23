package com.polycafe.api.service;

import com.polycafe.api.entity.SalaryTransaction;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.SalaryTransactionRepository;
import com.polycafe.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PayrollService {
    private final SalaryTransactionRepository salaryRepo;
    private final UserRepository userRepository;

    public PayrollService(SalaryTransactionRepository salaryRepo, UserRepository userRepository) {
        this.salaryRepo = salaryRepo;
        this.userRepository = userRepository;
    }

    // Nhân viên tạo lệnh rút tiền
    @Transactional
    public SalaryTransaction requestWithdrawal(Long userId, Double amount, String bankName, String accountNumber, String accountName, String note) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        if (user.getSalaryBalance() == null) user.setSalaryBalance(0.0);
        
        if (user.getSalaryBalance() < amount) {
            throw new RuntimeException("Số dư lương không đủ để thực hiện rút tiền.");
        }
        if (amount <= 0) {
            throw new RuntimeException("Số tiền rút phải lớn hơn 0.");
        }
        
        // Trừ tiền ngay lập tức khi tạo lệnh (để giữ tiền, tránh rút lố)
        user.setSalaryBalance(user.getSalaryBalance() - amount);
        userRepository.save(user);

        SalaryTransaction tx = new SalaryTransaction();
        tx.setUser(user);
        tx.setAmount(amount);
        tx.setType("WITHDRAW");
        tx.setStatus("PENDING");
        tx.setBankName(bankName);
        tx.setAccountNumber(accountNumber);
        tx.setAccountName(accountName);
        tx.setNote(note);
        return salaryRepo.save(tx);
    }

    // Admin duyệt rút tiền
    @Transactional
    public SalaryTransaction approveWithdrawal(Long txId) {
        SalaryTransaction tx = salaryRepo.findById(txId).orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch"));
        if (!"PENDING".equals(tx.getStatus())) throw new RuntimeException("Chỉ duyệt được lệnh PENDING");
        
        tx.setStatus("COMPLETED");
        tx.setProcessedAt(LocalDateTime.now());
        return salaryRepo.save(tx);
    }

    // Admin từ chối rút tiền (hoàn lại tiền)
    @Transactional
    public SalaryTransaction rejectWithdrawal(Long txId, String rejectReason) {
        SalaryTransaction tx = salaryRepo.findById(txId).orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch"));
        if (!"PENDING".equals(tx.getStatus())) throw new RuntimeException("Chỉ từ chối được lệnh PENDING");
        
        tx.setStatus("REJECTED");
        tx.setNote(tx.getNote() + " | TỪ CHỐI: " + rejectReason);
        tx.setProcessedAt(LocalDateTime.now());
        
        // Hoàn lại tiền cho nhân viên
        User user = tx.getUser();
        if (user.getSalaryBalance() == null) user.setSalaryBalance(0.0);
        user.setSalaryBalance(user.getSalaryBalance() + tx.getAmount());
        userRepository.save(user);
        
        return salaryRepo.save(tx);
    }

    // Admin thanh toán thủ công (ứng lương, thưởng, phạt)
    @Transactional
    public SalaryTransaction manualAdjustment(Long userId, Double amount, String type, String note) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        if (user.getSalaryBalance() == null) user.setSalaryBalance(0.0);
        if (amount <= 0) throw new RuntimeException("Số tiền phải lớn hơn 0.");
        
        if ("PAYMENT".equals(type) || "DEDUCTION".equals(type)) { // Trừ ví
            user.setSalaryBalance(user.getSalaryBalance() - amount);
        } else if ("BONUS".equals(type)) { // Cộng ví
            user.setSalaryBalance(user.getSalaryBalance() + amount);
        } else {
            throw new RuntimeException("Loại giao dịch không hợp lệ.");
        }
        userRepository.save(user);

        SalaryTransaction tx = new SalaryTransaction();
        tx.setUser(user);
        tx.setAmount(amount);
        tx.setType(type);
        tx.setStatus("COMPLETED");
        tx.setNote(note);
        tx.setProcessedAt(LocalDateTime.now());
        return salaryRepo.save(tx);
    }
    
    public List<SalaryTransaction> getMyHistory(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        return salaryRepo.findByUserOrderByCreatedAtDesc(user);
    }
    
    public List<SalaryTransaction> getAllTransactions() {
        return salaryRepo.findAllByOrderByCreatedAtDesc();
    }
}
