'use client';

import { useState } from 'react';
import Link from 'next/link';

export default function RegisterPage() {
  const [form, setForm] = useState({
    username: '', password: '', passwordConfirm: '', name: '', email: '', phone: '',
  });
  const [error, setError] = useState('');

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (form.password !== form.passwordConfirm) {
      setError('비밀번호가 일치하지 않습니다.');
      return;
    }
    setError('현재 회원가입 기능은 준비 중입니다.');
  }

  function set(key: string, value: string) {
    setForm((prev) => ({ ...prev, [key]: value }));
  }

  return (
    <div className="max-w-md mx-auto px-4 py-12">
      <div className="bg-white rounded-xl shadow p-8">
        <h1 className="text-2xl font-bold text-center text-gray-800 mb-8">회원가입</h1>

        <form onSubmit={handleSubmit} className="space-y-4">
          {[
            { key: 'username', label: '아이디', type: 'text', placeholder: '영문, 숫자 4~20자' },
            { key: 'password', label: '비밀번호', type: 'password', placeholder: '8자 이상' },
            { key: 'passwordConfirm', label: '비밀번호 확인', type: 'password', placeholder: '' },
            { key: 'name', label: '이름', type: 'text', placeholder: '실명 입력' },
            { key: 'email', label: '이메일', type: 'email', placeholder: 'example@email.com' },
            { key: 'phone', label: '전화번호', type: 'tel', placeholder: '010-0000-0000' },
          ].map(({ key, label, type, placeholder }) => (
            <div key={key}>
              <label className="block text-sm font-medium text-gray-700 mb-1">{label}</label>
              <input
                type={type}
                value={(form as Record<string, string>)[key]}
                onChange={(e) => set(key, e.target.value)}
                placeholder={placeholder}
                className="w-full border border-gray-300 rounded-lg px-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>
          ))}

          {error && (
            <p className="text-sm text-red-600 bg-red-50 border border-red-200 px-3 py-2 rounded">
              {error}
            </p>
          )}

          <button
            type="submit"
            className="w-full bg-blue-600 text-white py-2.5 rounded-lg font-semibold hover:bg-blue-700 transition mt-2"
          >
            회원가입
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-gray-500">
          이미 계정이 있으신가요?{' '}
          <Link href="/login" className="text-blue-600 hover:underline">로그인</Link>
        </p>
      </div>
    </div>
  );
}
