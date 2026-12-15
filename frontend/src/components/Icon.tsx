import type { ReactNode } from 'react'

const cut = { fill: 'none', stroke: 'var(--color-layer)', strokeWidth: 2.2, strokeLinecap: 'round', strokeLinejoin: 'round' } as const
const line = { fill: 'none', stroke: 'currentColor', strokeWidth: 2.4, strokeLinecap: 'round', strokeLinejoin: 'round' } as const

const SHAPES = {
  logo: (
    <>
      <circle cx="12" cy="12" r="10" />
      <circle cx="12" cy="12" r="5.6" fill="var(--color-layer)" />
      <circle cx="12" cy="12" r="2.4" />
    </>
  ),
  user: (
    <>
      <circle cx="12" cy="8" r="4.2" />
      <path d="M3.5 20.2a8.5 8.5 0 0117 0c0 .7-.6 1.3-1.3 1.3H4.8c-.7 0-1.3-.6-1.3-1.3z" />
    </>
  ),
  check: (
    <>
      <circle cx="12" cy="12" r="10" />
      <path d="M7.5 12.4l3 3 6-6.3" {...cut} />
    </>
  ),
  close: (
    <>
      <circle cx="12" cy="12" r="10" />
      <path d="M8.5 8.5l7 7M15.5 8.5l-7 7" {...cut} />
    </>
  ),
  document: (
    <>
      <path d="M6.5 2h7.2c.5 0 1 .2 1.4.6l4.3 4.3c.4.4.6.9.6 1.4v11.2A2.5 2.5 0 0117.5 22h-11A2.5 2.5 0 014 19.500v-15A2.5 2.5 0 016.5 2z" />
      <path d="M8.5 12.500h7M8.5 16.500h5" {...cut} />
    </>
  ),
  building: (
    <>
      <path d="M5 3.500C5 2.700 5.700 2 6.500 2h11c.8 0 1.500.7 1.500 1.500V22H5z" />
      <path d="M9 7h1.500M13.500 7H15M9 11h1.500M13.500 11H15M12 22v-5" {...cut} />
    </>
  ),
  filter: (
    <>
      <rect x="3" y="5" width="18" height="2.800" rx="1.400" />
      <rect x="6" y="10.600" width="12" height="2.800" rx="1.400" />
      <rect x="9.500" y="16.200" width="5" height="2.800" rx="1.400" />
    </>
  ),
  link: <path d="M9 5h10v10M19 5L6 18" {...line} />,
  plus: <path d="M12 5v14M5 12h14" {...line} />,
  remove: <path d="M7 7l10 10M17 7L7 17" {...line} />,
  LANGUAGE: (
    <>
      <path d="M4.5 3.5h15A2.5 2.5 0 0122 6v9a2.5 2.5 0 01-2.5 2.5H13l-4.6 3.7c-.5.4-1.200 0-1.200-.6V17.5H4.5A2.5 2.5 0 012 15V6a2.5 2.5 0 012.500-2.500z" />
      <path d="M7.500 8.800h9M7.500 12.400h5.500" {...cut} />
    </>
  ),
  KOREAN_HISTORY: (
    <>
      <path d="M5 4.500A2.500 2.500 0 017.500 2H18a1.500 1.500 0 011.500 1.500V20.500A1.500 1.500 0 0118 22H7.500A2.500 2.500 0 015 19.500z" />
      <path d="M9 7.500h6.500M9 11.500h6.500M9 17.500h9" {...cut} />
    </>
  ),
  ENGINEERING: (
    <>
      <path d="M10.700 2.400a2.600 2.600 0 012.600 0l6.400 3.700a2.600 2.600 0 011.300 2.250v7.300a2.600 2.600 0 01-1.300 2.250l-6.400 3.700a2.600 2.600 0 01-2.600 0l-6.400-3.700A2.600 2.600 0 013 15.650v-7.300A2.600 2.600 0 014.300 6.100z" />
      <circle cx="12" cy="12" r="3.400" fill="var(--color-layer)" />
    </>
  ),
  IT: (
    <>
      <rect x="2" y="3.500" width="20" height="13.500" rx="2.500" />
      <rect x="7.500" y="19" width="9" height="2.400" rx="1.200" />
      <path d="M9.500 8l-2.300 2.250L9.500 12.500M14.500 8l2.300 2.250-2.300 2.250" {...cut} />
    </>
  ),
  DATA: (
    <>
      <rect x="3" y="12" width="4.800" height="9.500" rx="1.400" />
      <rect x="9.600" y="7" width="4.800" height="14.500" rx="1.400" />
      <rect x="16.200" y="2.500" width="4.800" height="19" rx="1.400" />
    </>
  ),
  FINANCE: (
    <>
      <circle cx="12" cy="12" r="10" />
      <path d="M7.500 8.500l1.700 7 2.800-6 2.800 6 1.700-7" {...cut} />
    </>
  ),
  ACCOUNTING: (
    <>
      <rect x="4" y="2" width="16" height="20" rx="2.800" />
      <path d="M8 7h8" {...cut} />
      <path d="M8.300 12.200h.01M12 12.200h.01M15.700 12.200h.01M8.300 16.600h.01M12 16.600h.01M15.700 16.600h.01" {...cut} strokeWidth={2.600} />
    </>
  ),
  COMPUTER: (
    <>
      <rect x="2" y="5.500" width="20" height="13" rx="2.800" />
      <path d="M6.300 10h.01M10.100 10h.01M13.900 10h.01M17.700 10h.01M7.500 14.300h9" {...cut} />
    </>
  ),
  DEGREE: (
    <>
      <path d="M11.100 3.300a2 2 0 011.800 0l9.300 4.600c.7.400.7 1.400 0 1.800l-9.300 4.600a2 2 0 01-1.800 0L1.800 9.700c-.700-.400-.700-1.400 0-1.800z" />
      <path d="M5.500 13.400v3.300c0 1.700 2.900 3.300 6.500 3.300s6.500-1.600 6.500-3.300v-3.300l-5.200 2.600a3 3 0 01-2.600 0z" />
    </>
  ),
  ETC: (
    <>
      <circle cx="12" cy="9" r="7" />
      <path d="M7.800 14.300L6.300 21.100c-.1.600.5 1 1 .7L12 19l4.700 2.800c.5.300 1.100-.1 1-.7l-1.500-6.800z" />
      <path d="M9.200 9l2 2 3.600-3.800" {...cut} />
    </>
  ),
  chevron: <path d="M6 9l6 6 6-6" {...line} />,
} satisfies Record<string, ReactNode>

export type IconName = keyof typeof SHAPES

export function Icon({ name, size = 20 }: { name: IconName; size?: number }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="currentColor" aria-hidden>
      {SHAPES[name]}
    </svg>
  )
}
