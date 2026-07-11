'use client';

import { useRouter } from 'next/navigation';
import { useState } from 'react';
import type { Category, EstimateFormData, HardcoverOptions } from '@/types/estimate';
import {
  SIZE_OPTIONS,
  BIND_OPTIONS,
  BOOK_VAR_OPTIONS,
  BON1_PAPER_OPTIONS,
  getWeightsForPaper,
  getMyunjWeightsForPaper,
  hasMeunj,
  hasBon2,
  COLOR_OPTIONS,
  COLOR_OPTIONS_PAM,
  COLOR_OPTIONS_MYUN,
  COATING_OPTIONS,
  DEFAULT_HARDCOVER,
  DEFAULT_COVER_POST,
} from '@/types/estimate';
import HardcoverModal from './HardcoverModal';
import CoverPostProcessPanel from './CoverPostProcessPanel';
import { buildApiSpec, SPEC_ISSUES } from '@/lib/buildApiSpec';

interface Props {
  category: Category;
}

function today() {
  return new Date().toISOString().slice(0, 10);
}
