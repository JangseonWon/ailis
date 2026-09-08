import { Editor, EditorProps, EditorTextChangeEvent } from 'primereact/editor'
import React, { useState } from 'react'

function FormEditor(props: EditorProps) {
  const [text, setText] = useState<string>('')

  return (
    <Editor
      style={{ height: '230px' }}
      value={text}
      onTextChange={(e: EditorTextChangeEvent) => setText(e.htmlValue ?? '')}
      {...props}
    />
  )
}

export default FormEditor
