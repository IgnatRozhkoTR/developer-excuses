package com.epam.conference.excuses.client;

import com.epam.conference.excuses.enums.DataCenterStatus;

import java.util.List;
import java.util.Map;

public interface DataCenterClient {
    Map<String, DataCenterStatus> getDataCenterStatuses(List<String> regions);
}