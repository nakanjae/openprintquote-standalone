package io.openprintquote.standalone.web;

import java.util.List;
import java.util.Map;

/** private quote-api의 {@code CalcData}와 동일한 응답 계약 — 데모 웹클라이언트가 그대로 재사용한다. */
public class CalcData {

    private double allTotal;
    private List<Map<String, Object>> est = List.of();
    private String spec = "";
    private String estDate = "";
    private String msg = "";
    private Map<String, Object> specClass;

    public double getAllTotal() { return allTotal; }
    public void setAllTotal(double allTotal) { this.allTotal = allTotal; }

    public List<Map<String, Object>> getEst() { return est; }
    public void setEst(List<Map<String, Object>> est) { this.est = est; }

    public String getSpec() { return spec; }
    public void setSpec(String spec) { this.spec = spec; }

    public String getEstDate() { return estDate; }
    public void setEstDate(String estDate) { this.estDate = estDate; }

    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }

    public Map<String, Object> getSpecClass() { return specClass; }
    public void setSpecClass(Map<String, Object> specClass) { this.specClass = specClass; }
}
