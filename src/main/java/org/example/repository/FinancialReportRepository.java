package org.example.repository;

import org.example.model.FinancialReport;
import org.example.model.Immeuble;
import org.example.diti4_examen_java.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialReportRepository extends JpaRepository<FinancialReport, Long> {
    
    List<FinancialReport> findByOwner(User owner);
    
    List<FinancialReport> findByOwnerAndType(User owner, FinancialReport.ReportType type);
    
    List<FinancialReport> findByImmeuble(Immeuble immeuble);
    
    Optional<FinancialReport> findByOwnerAndPeriodeAndType(User owner, YearMonth periode, FinancialReport.ReportType type);
    
    Optional<FinancialReport> findByOwnerAndImmeubleAndPeriode(User owner, Immeuble immeuble, YearMonth periode);
    
    @Query("SELECT fr FROM FinancialReport fr WHERE fr.owner = :owner AND fr.periode >= :startPeriod AND fr.periode <= :endPeriod ORDER BY fr.periode DESC")
    List<FinancialReport> findByOwnerAndPeriodRange(@Param("owner") User owner, @Param("startPeriod") YearMonth startPeriod, @Param("endPeriod") YearMonth endPeriod);
    
    @Query("SELECT fr FROM FinancialReport fr WHERE fr.owner = :owner ORDER BY fr.periode DESC")
    List<FinancialReport> findByOwnerOrderByPeriodeDesc(@Param("owner") User owner);
    
    @Query("SELECT AVG(fr.roi) FROM FinancialReport fr WHERE fr.owner = :owner AND fr.type = 'MONTHLY' AND fr.periode >= :startPeriod")
    Double getAverageROIByOwnerSince(@Param("owner") User owner, @Param("startPeriod") YearMonth startPeriod);
    
    @Query("SELECT SUM(fr.revenuTotal) FROM FinancialReport fr WHERE fr.owner = :owner AND fr.periode >= :startPeriod AND fr.periode <= :endPeriod")
    java.math.BigDecimal getTotalRevenueByOwnerAndPeriod(@Param("owner") User owner, @Param("startPeriod") YearMonth startPeriod, @Param("endPeriod") YearMonth endPeriod);
    
    @Query("SELECT SUM(fr.beneficeNet) FROM FinancialReport fr WHERE fr.owner = :owner AND fr.periode >= :startPeriod AND fr.periode <= :endPeriod")
    java.math.BigDecimal getTotalProfitByOwnerAndPeriod(@Param("owner") User owner, @Param("startPeriod") YearMonth startPeriod, @Param("endPeriod") YearMonth endPeriod);
    
    @Query("SELECT fr FROM FinancialReport fr WHERE fr.owner = :owner AND fr.type = 'MONTHLY' ORDER BY fr.periode DESC LIMIT 12")
    List<FinancialReport> getLast12MonthsReports(@Param("owner") User owner);
}