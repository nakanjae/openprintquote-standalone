'use client';

import Link from 'next/link';
import { useState } from 'react';

const CATEGORY_MENUS = [
  { label: '옵셋서적인쇄', href: '/estimate?category=book' },
  { label: '옵셋포스터팜플렛인쇄', href: '/estimate?category=pam' },
  { label: '카다로고인쇄', href: '/estimate?category=cada' },
  { label: '디지탈서적인쇄', href: '/estimate?category=digBook' },
  { label: '디지탈팜플렛인쇄', href: '/estimate?category=digPam' },
  { label: '디지탈윤전인쇄', href: '/estimate?category=digRotary' },
];

export default function Header() {
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <header className="bg-white shadow-md">
      {/* 로고 + 네비 */}
      <div className="max-w-7xl mx-auto px-4">
        <div className="flex items-center justify-between h-16">
          <Link href="/" className="text-2xl font-bold text-blue-700">
            OpenPrintQuote
          </Link>

          {/* 데스크탑 메뉴 */}
          <nav className="hidden md:flex items-center gap-6 text-sm font-medium">
            <Link href="/" className="text-gray-700 hover:text-blue-600">HOME</Link>
            {CATEGORY_MENUS.map((m) => (
              <Link key={m.href} href={m.href} className="text-gray-700 hover:text-blue-600">
                {m.label}
              </Link>
            ))}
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
          {CATEGORY_MENUS.map((m) => (
            <Link key={m.href} href={m.href} className="block py-2 text-sm text-gray-700">
              {m.label}
            </Link>
          ))}
        </div>
      )}
    </header>
  );
}
