package com.magicinventory.server.repository;

import java.io.InputStream;

public interface InventoryRepositoryCustom {
    String storeImage(InputStream content, String filename);
}
