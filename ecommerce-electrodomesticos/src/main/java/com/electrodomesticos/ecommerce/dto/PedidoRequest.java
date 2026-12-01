package com.electrodomesticos.ecommerce.dto;

import java.util.ArrayList;
import java.util.List;

public class PedidoRequest {

    private List<ItemPedidoRequest> items = new ArrayList<>();

    public PedidoRequest() {
    }

    public List<ItemPedidoRequest> getItems() {
        return items;
    }

    public void setItems(List<ItemPedidoRequest> items) {
        this.items = items;
    }
}
