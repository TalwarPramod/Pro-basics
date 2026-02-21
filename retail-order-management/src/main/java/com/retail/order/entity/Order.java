package com.retail.order.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 255)
    private String name;

    @Column(length = 100)
    private String type;

    @Column(length = 50)
    private String status;

    @Column(name = "iscompleted", nullable = false)
    private Boolean completed = false;
    
    @Column(name = "ordered_date")
    private LocalDate orderedDate;
    
    @Column(name = "total_payment")
    private BigDecimal totalPayment;
    
    @Column(name = "gst")
    private BigDecimal gst;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "food", columnDefinition = "jsonb")
    private List<String> food;
}
