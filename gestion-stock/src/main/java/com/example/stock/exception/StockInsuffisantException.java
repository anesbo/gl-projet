package com.example.stock.exception;

public class StockInsuffisantException extends MetierException {

    public StockInsuffisantException(String designationProduit, int demande, int disponible) {
        super(String.format(
                "Stock insuffisant pour « %s » : demandé %d, disponible %d.",
                designationProduit, demande, disponible));
    }
}
