package io.openprintquote.engine.domain;

/**
 * 인쇄 부위. 판걸이(imposition) 규칙이 부위마다 다르다.
 * (구형: getCadaCoverPrintDanga / getCadaMyunPrintDanga / getCadaBonPrintDanga 로 분리돼 있던 것)
 */
public enum PrintPart {
    COVER,   // 표지 (세네카 고려, 날개 영향 큼)
    MYUN,    // 면지
    BODY     // 본문
}
