package io.openprintquote.engine.calculation.print.offset;

/**
 * A5/B5 합판 표지의 가격 산정 명세 — 레거시 역추적 결과(라이브 실측 검증).
 *
 * <p>합판 표지는 표준 연수표 collapse 를 쓰지 않고, <b>곱셈 R(통수)의 분모와 단가 인덱스의 분모가
 * 따로</b> 동작한다. 인쇄비 = 도수 × multR × 통당[prefix_priceIdx].
 * <ul>
 *   <li>multR     = ⌈부수 / (500 × multNup)⌉</li>
 *   <li>priceIdx  = min(⌈부수 / (500 × priceNup)⌉, cap)</li>
 *   <li>통당단가   = onesheetprint.{pricePrefix}_{priceIdx}R</li>
 * </ul>
 *
 * @param multNup     통수 분모용 N-up
 * @param priceNup    단가 인덱스 분모용 N-up (실측상 4케이스 모두 4 = ⌈부수/2000⌉)
 * @param pricePrefix 단가 접두(gukjun/sa3/guk2 …, collapse 없음)
 * @param cap         단가 인덱스 상한
 */
public record CombinedCoverPlate(int multNup, int priceNup, String pricePrefix, int cap) {}
