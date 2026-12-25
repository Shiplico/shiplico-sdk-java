package com.shiplico.service;

import com.shiplico.ApiClient;
import com.shiplico.Page;
import com.shiplico.model.Parcel;
import java.util.Map;

/** Reads the parcels. */
public final class ParcelService {
    private final ApiClient api;

    public ParcelService(ApiClient api) {
        this.api = api;
    }

    public Parcel retrieve(String reference) {
        return api.request("GET", "/parcels/" + ApiClient.encode(reference), null, Parcel.class);
    }

    public Page<Parcel> list() {
        return list(Map.of());
    }

    /**
     * @param filters status, trackingNumber, labelledAt[after], labelledAt[before], page and itemsPerPage (up to 200)
     */
    public Page<Parcel> list(Map<String, ?> filters) {
        return api.page("/parcels", filters, Parcel.class);
    }
}
