package io.openprintquote.engine.calculation.bind;

/**
 * 제본 방식 — 구형 bindVal 문자열 매핑. (하드커버 계열은 별도 처리 예정 — 여기선 무선/중철만.)
 */
public enum BindKind {
    SOFT_LEFT("무선(좌철)", "무선_좌철", "soft_left_base", "무_좌_기본비"),
    SOFT_TOP ("무선(상철)", "무선_상철", "soft_top_base", "무_상_기본비"),
    JUNG_LEFT("중철(좌철)", "중철_좌철", "jung_left_base", "중_좌_기본비"),
    JUNG_TOP ("중철(상철)", "중철_상철", "jung_top_base", "중_상_기본비");

    public final String bindVal;
    public final String way;        // cada.a4_{busu}.{way}
    public final String baseName;   // cada.{baseName}.{baseWay} (기본 floor)
    public final String baseWay;

    BindKind(String bindVal, String way, String baseName, String baseWay) {
        this.bindVal = bindVal;
        this.way = way;
        this.baseName = baseName;
        this.baseWay = baseWay;
    }

    public static BindKind from(String bindVal) {
        BindKind k = fromOrNull(bindVal);
        if (k != null) return k;
        throw new UnsupportedOperationException("지원하지 않는 제본(무선/중철만): " + bindVal);
    }

    /** 견적서 est content — 무선/중철 구분. */
    public String displayName() {
        return switch (this) {
            case SOFT_LEFT, SOFT_TOP -> " - 무선제본";
            case JUNG_LEFT, JUNG_TOP -> " - 중철제본";
        };
    }

    public static BindKind fromOrNull(String bindVal) {
        for (BindKind k : values()) {
            if (k.bindVal.equals(bindVal)) return k;
        }
        return null;
    }
}
