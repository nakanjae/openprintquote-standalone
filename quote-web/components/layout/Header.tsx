'use client';

import Link from 'next/link';
import { useState } from 'react';

const ESTIMATE_MENUS = [
  { label: '옵셋서적·카달로그', href: '/estimate?category=book' },
  { label: '옵셋 포스터·팜플렛', href: '/estimate?category=pam' },
  { label: '카다로그인쇄', href: '/estimate?category=cada' },
  { label: '디지탈서적인쇄', href: '/estimate?category=digBook' },
  { label: '디지탈낱장인쇄', href: '/estimate?category=digPam' },
];

export default function Header() {
  const [mobileOpen, setMobileOpen] = useState(false);
  const [estimateOpen, setEstimateOpen] = useState(false);

  return (
    <header className="bg-white shadow-md">
      {/* 상단 로그인 바 */}
      <div className="border-b border-gray-100">
        <div className="max-w-7xl mx-auto px-4 flex justify-end items-center h-9 text-sm gap-4">
          <Link href="/login" className="text-gray-600 hover:text-blue-600">로그인</Link>
          <Link href="/register" className="text-gray-600 hover:text-blue-600">회원가입</Link>
        </div>
      </div>

      {/* 로고 + 네비 */}
      <div className="max-w-7xl mx-auto px-4">
        <div className="flex items-center justify-between h-16">
          <Link href="/" className="text-2xl font-bold text-blue-700">
            OpenPrintQuote
          </Link>

          {/* 데스크탑 메뉴 */}
          <nav className="hidden md:flex items-center gap-8 text-sm font-medium">
            <Link href="/" className="text-gray-700 hover:text-blue-600">HOME</Link>
            <Link href="/about" className="text-gray-700 hover:text-blue-600">회사소개</Link>

            {/* 자동견적 드롭다운 */}
            <div className="relative group">
              <button className="text-gray-700 hover:text-blue-600 flex items-center gap-1">
                자동견적 주문 <span className="text-xs">▼</span>
              </button>
              <div className="absolute top-full left-0 hidden group-hover:block bg-white shadow-lg rounded border min-w-48 z-50">
                {ESTIMATE_MENUS.map((m) => (
                  <Link
                    key={m.href}
                    href={m.href}
                    className="block px-4 py-2 text-sm text-gray-700 hover:bg-blue-50 hover:text-blue-600"
                  >
                    · {m.label}
                  </Link>
                ))}
              </div>
            </div>

            <Link href="/board" className="text-gray-700 hover:text-blue-600">공지사항</Link>
            <Link href="/about#contact" className="text-gray-700 hover:text-blue-600">고객센터</Link>
          </nav>

          {/* 모바일 햄버거 */}
          <button
            className="md:hidden p-2 text-gray-600"
            onClick={() => setMobileOpen(!mobileOpen)}
          >
            <span className="block w-6 h-0.5 bg-current mb-1" />
            <span className="block w-6 h-0.5 bg-current mb-1" />
            <span className="block w-6 h-0.5 bg-current" />
          </button>
        </div>
      </div>

      {/* 모바일 메뉴 */}
      {mobileOpen && (
        <div className="md:hidden border-t bg-white px-4 pb-4">
          <Link href="/" className="block py-2 text-gray-700">HOME</Link>
          <Link href="/about" className="block py-2 text-gray-700">회사소개</Link>
          <button
            className="block py-2 text-gray-700 w-full text-left"
            onClick={() => setEstimateOpen(!estimateOpen)}
          >
            자동견적 주문 {estimateOpen ? '▲' : '▼'}
          </button>
          {estimateOpen && (
            <div className="pl-4">
              {ESTIMATE_MENUS.map((m) => (
                <Link key={m.href} href={m.href} className="block py-1 text-sm text-gray-600">
                  · {m.label}
                </Link>
              ))}
            </div>
          )}
          <Link href="/board" className="block py-2 text-gray-700">공지사항</Link>
        </div>
      )}
    </header>
  );
}
