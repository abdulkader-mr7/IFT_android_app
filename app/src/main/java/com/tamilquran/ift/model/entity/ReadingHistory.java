package com.tamilquran.ift.model.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReadingHistory {

    public SuraProgress primary;
    public final List<SuraProgress> references = new ArrayList<>();
    public final Map<Integer, SuraProgress> progressBySura = new HashMap<>();
}
