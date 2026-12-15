import { useRef, useState } from 'react'
import { submitInquiry } from '../api'
import { ApiError } from '../api/types'
import { Icon } from './Icon'
import { Field } from './ui'

const MAX_LENGTH = 2000

export function InquiryDialog() {
  const dialog = useRef<HTMLDialogElement>(null)
  const [content, setContent] = useState('')
  const [contact, setContact] = useState('')
  const [message, setMessage] = useState('')
  const [sent, setSent] = useState(false)

  const submit = async () => {
    if (content.trim() === '') {
      setMessage('문의 내용을 적어 주세요.')
      return
    }
    try {
      await submitInquiry(content, contact)
      setSent(true)
      setContent('')
      setContact('')
      setMessage('')
    } catch (error) {
      setMessage(error instanceof ApiError ? error.message : '문의를 보내지 못했습니다. 잠시 뒤 다시 시도해 주세요.')
    }
  }

  const open = () => {
    setSent(false)
    setMessage('')
    dialog.current?.showModal()
  }

  return (
    <>
      <button className="count as-button" onClick={open}>
        <Icon name="LANGUAGE" size={16} />
        문의하기
      </button>
      <dialog ref={dialog} className="dialog">
        <h2 className="card-title">문의하기</h2>
        {sent ? (
          <p className="notice positive">문의가 접수되었습니다. 남겨 주신 내용은 서비스 개선에 반영하겠습니다.</p>
        ) : (
          <div className="stack">
            <Field label="문의 내용" hint={`없는 공고, 빠진 자격증, 틀린 점수처럼 필요한 점을 적어 주세요. ${content.length} / ${MAX_LENGTH}자`} error={message}>
              <textarea rows={6} maxLength={MAX_LENGTH} value={content} onChange={(event) => setContent(event.target.value)} />
            </Field>
            <Field label="답변받을 연락처 (선택)" hint="적지 않아도 됩니다. 적은 연락처는 답변에만 씁니다.">
              <input value={contact} maxLength={200} placeholder="이메일" onChange={(event) => setContact(event.target.value)} />
            </Field>
          </div>
        )}
        <div className="row" style={{ marginTop: 16, justifyContent: 'flex-end' }}>
          <button className="pill" onClick={() => dialog.current?.close()}>
            닫기
          </button>
          {!sent && (
            <button className="button" style={{ height: 40 }} onClick={submit}>
              보내기
            </button>
          )}
        </div>
      </dialog>
    </>
  )
}
