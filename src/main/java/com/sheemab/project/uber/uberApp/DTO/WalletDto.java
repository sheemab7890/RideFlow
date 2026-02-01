package com.sheemab.project.uber.uberApp.DTO;




import lombok.Data;

import java.util.List;
@Data
public class WalletDto {

    private Long id;

    private UserDto user;

    private Double balance;

    private List<WalletTransactionDto> transaction;
}
