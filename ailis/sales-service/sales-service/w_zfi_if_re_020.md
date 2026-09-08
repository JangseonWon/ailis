forward
global type w_zfi_if_re_020 from window
end type
type st_7 from statictext within w_zfi_if_re_020
end type
type dw_it_713 from datawindow within w_zfi_if_re_020
end type
type i_date_to from singlelineedit within w_zfi_if_re_020
end type
type i_date_from from singlelineedit within w_zfi_if_re_020
end type
type sle_1 from singlelineedit within w_zfi_if_re_020
end type
type st_29 from statictext within w_zfi_if_re_020
end type
type e_message from singlelineedit within w_zfi_if_re_020
end type
type st_28 from statictext within w_zfi_if_re_020
end type
type e_ifrtc from singlelineedit within w_zfi_if_re_020
end type
type st_27 from statictext within w_zfi_if_re_020
end type
type cb_1 from commandbutton within w_zfi_if_re_020
end type
type s_bankn from singlelineedit within w_zfi_if_re_020
end type
type st_6 from statictext within w_zfi_if_re_020
end type
type st_5 from statictext within w_zfi_if_re_020
end type
type st_4 from statictext within w_zfi_if_re_020
end type
type i_bukrs from singlelineedit within w_zfi_if_re_020
end type
type st_3 from statictext within w_zfi_if_re_020
end type
type st_2 from statictext within w_zfi_if_re_020
end type
type st_1 from statictext within w_zfi_if_re_020
end type
type s_lisgc from singlelineedit within w_zfi_if_re_020
end type
end forward

global type w_zfi_if_re_020 from window
integer width = 5065
integer height = 2856
boolean titlebar = true
string title = "zfi_if_re_020"
boolean controlmenu = true
boolean minbox = true
boolean maxbox = true
boolean resizable = true
long backcolor = 67108864
string icon = "AppIcon!"
boolean center = true
st_7 st_7
dw_it_713 dw_it_713
i_date_to i_date_to
i_date_from i_date_from
sle_1 sle_1
st_29 st_29
e_message e_message
st_28 st_28
e_ifrtc e_ifrtc
st_27 st_27
cb_1 cb_1
s_bankn s_bankn
st_6 st_6
st_5 st_5
st_4 st_4
i_bukrs i_bukrs
st_3 st_3
st_2 st_2
st_1 st_1
s_lisgc s_lisgc
end type
global w_zfi_if_re_020 w_zfi_if_re_020

type variables
//
Oleobject 	pblogin, pbobject, ltable, ltablerows, addrows
end variables

on w_zfi_if_re_020.create
this.st_7=create st_7
this.dw_it_713=create dw_it_713
this.i_date_to=create i_date_to
this.i_date_from=create i_date_from
this.sle_1=create sle_1
this.st_29=create st_29
this.e_message=create e_message
this.st_28=create st_28
this.e_ifrtc=create e_ifrtc
this.st_27=create st_27
this.cb_1=create cb_1
this.s_bankn=create s_bankn
this.st_6=create st_6
this.st_5=create st_5
this.st_4=create st_4
this.i_bukrs=create i_bukrs
this.st_3=create st_3
this.st_2=create st_2
this.st_1=create st_1
this.s_lisgc=create s_lisgc
this.Control[]={this.st_7,&
this.dw_it_713,&
this.i_date_to,&
this.i_date_from,&
this.sle_1,&
this.st_29,&
this.e_message,&
this.st_28,&
this.e_ifrtc,&
this.st_27,&
this.cb_1,&
this.s_bankn,&
this.st_6,&
this.st_5,&
this.st_4,&
this.i_bukrs,&
this.st_3,&
this.st_2,&
this.st_1,&
this.s_lisgc}
end on

on w_zfi_if_re_020.destroy
destroy(this.st_7)
destroy(this.dw_it_713)
destroy(this.i_date_to)
destroy(this.i_date_from)
destroy(this.sle_1)
destroy(this.st_29)
destroy(this.e_message)
destroy(this.st_28)
destroy(this.e_ifrtc)
destroy(this.st_27)
destroy(this.cb_1)
destroy(this.s_bankn)
destroy(this.st_6)
destroy(this.st_5)
destroy(this.st_4)
destroy(this.i_bukrs)
destroy(this.st_3)
destroy(this.st_2)
destroy(this.st_1)
destroy(this.s_lisgc)
end on

event close;//
//접속 종료
pblogin.connection.logoff
MessageBox("","R/3 접속 종료")
Destroy pblogin
Return;
end event

event open;//
Boolean 	lb_return = False

pblogin = Create oleobject
pblogin.ConnectToNewObject("SAP.Functions")


pblogin.connection.SystemNumber = "01"
// 개발
//pblogin.connection.ApplicationServer = "172.16.2.35"			//SAP IP 주소
// 품질
pblogin.connection.ApplicationServer = "172.16.2.180"			//SAP IP 주소
// 운영
//pblogin.connection.ApplicationServer = "172.16.2.30"			//SAP IP 주소
pblogin.connection.Client = "100"									//클라이언트 번호
pblogin.connection.User = "rfcuser"								//SAP User Id
pblogin.connection.Language = "KO"
pblogin.connection.Password = "654321"						//User Password
pblogin.Connection.CodePage = "8500"							//한글 깨짐 방지.

/*
//운영
pblogin.connection.SystemNumber = "01"
pblogin.connection.ApplicationServer = "172.16.2.30"			//SAP IP 주소
pblogin.connection.Client = "100"									//클라이언트 번호
pblogin.connection.User = "rfcuser"								//SAP User Id
pblogin.connection.Language = "KO"
pblogin.connection.Password = "654321"						//User Password
pblogin.Connection.CodePage = "8500"							//한글 깨짐 방지.
*/

lb_return = pblogin.connection.logon(0, True)
If		lb_return = True Then

		//MessageBox("","R/3 접속 성공")
		ltable = pblogin.Add("ZFI_IF_RE_020")		// RFC Function명
		
	Else
		MessageBox("","R/3 접속 실패")
		Return;
End If;
end event

type st_7 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 740
integer width = 526
integer height = 68
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "Cell (IT_713)"
boolean focusrectangle = false
end type

type dw_it_713 from datawindow within w_zfi_if_re_020
integer x = 91
integer y = 828
integer width = 4837
integer height = 1540
integer taborder = 30
string title = "none"
string dataobject = "dw_it_713"
boolean hscrollbar = true
boolean vscrollbar = true
boolean livescroll = true
borderstyle borderstyle = styleraised!
end type

type i_date_to from singlelineedit within w_zfi_if_re_020
integer x = 1454
integer y = 280
integer width = 457
integer height = 76
integer taborder = 40
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
string text = "20251231"
borderstyle borderstyle = styleraised!
end type

type i_date_from from singlelineedit within w_zfi_if_re_020
integer x = 974
integer y = 280
integer width = 457
integer height = 76
integer taborder = 20
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
string text = "20250101"
borderstyle borderstyle = styleraised!
end type

type sle_1 from singlelineedit within w_zfi_if_re_020
integer x = 1454
integer y = 548
integer width = 457
integer height = 76
integer taborder = 30
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
boolean enabled = false
string text = "외환은행"
borderstyle borderstyle = styleraised!
end type

type st_29 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 2416
integer width = 526
integer height = 68
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "imports"
boolean focusrectangle = false
end type

type e_message from singlelineedit within w_zfi_if_re_020
integer x = 987
integer y = 2596
integer width = 3941
integer height = 76
integer taborder = 80
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
borderstyle borderstyle = styleraised!
end type

type st_28 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 2596
integer width = 882
integer height = 76
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "결과메시지"
boolean border = true
borderstyle borderstyle = styleraised!
boolean focusrectangle = false
end type

type e_ifrtc from singlelineedit within w_zfi_if_re_020
integer x = 987
integer y = 2508
integer width = 3941
integer height = 76
integer taborder = 80
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
borderstyle borderstyle = styleraised!
end type

type st_27 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 2508
integer width = 882
integer height = 76
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "리턴매개변수"
boolean border = true
borderstyle borderstyle = styleraised!
boolean focusrectangle = false
end type

type cb_1 from commandbutton within w_zfi_if_re_020
integer x = 4471
integer y = 2392
integer width = 457
integer height = 104
integer taborder = 80
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
string text = "확인"
end type

event clicked;//
Long			ll_stc
String			ls_bankl, ls_bankn, ls_gjahr, ls_belnr, ls_budat, ls_wrbtr, ls_avlamt, ls_waers, ls_sgtxt
Datetime		ld_budat

ltable.exports("I_BUKRS").VALUE = i_bukrs.text					//SAP 회사코드 (의료재단 : 3300)
ltable.exports("I_DATE_FROM").VALUE = i_date_from.text		//입금일 FROM
ltable.exports("I_DATE_TO").VALUE = i_date_to.text				//입금일 TO

//
ltablerows = ltable.Tables("IT_712")																	// SAP Table
addrows = ltablerows.Rows.Add

addrows.value("BANKL", s_lisgc.text);
addrows.value("BANKN", s_bankn.text);

dw_it_713.Reset();

If		ltable.Call = True Then

		e_ifrtc.text = ltable.imports("E_IFRTC").VALUE												//Return Code

		If		(e_ifrtc.text = "S") Then

				For	ll_stc = 1 To ltable.Tables("IT_713").Rowcount
					
						ls_bankl = ltable.Tables.Item( "IT_713" ).Cell( ll_stc, "BANKL" )		//은행번호
						ls_bankn = ltable.Tables.Item( "IT_713" ).Cell( ll_stc, "BANKN" )		//계좌번호
						ls_gjahr = ltable.Tables.Item( "IT_713" ).Cell( ll_stc, "GJAHR" )		//회계연도
						ls_belnr = ltable.Tables.Item( "IT_713" ).Cell( ll_stc, "BELNR" )			//가수금 전표번호
						ld_budat = ltable.Tables.Item( "IT_713" ).Cell( ll_stc, "BUDAT" )		//입금일
						ls_budat = String(ld_budat, 'yyyymmdd')
						ls_wrbtr = ltable.Tables.Item( "IT_713" ).Cell( ll_stc, "WRBTR" )		//입금액
						ls_avlamt = ltable.Tables.Item( "IT_713" ).Cell( ll_stc, "AVLAMT" )	//미정산금액
						ls_waers = ltable.Tables.Item( "IT_713" ).Cell( ll_stc, "WAERS" )		//통화
						ls_sgtxt = ltable.Tables.Item( "IT_713" ).Cell( ll_stc, "SGTXT" )	 	//적요

						dw_it_713.InsertRow ( ll_stc )
						
						dw_it_713.SetItem ( ll_stc, "BANKL", ls_bankl )
						dw_it_713.SetItem ( ll_stc, "BANKN", ls_bankn )
						dw_it_713.SetItem ( ll_stc, "GJAHR", ls_gjahr )
						dw_it_713.SetItem ( ll_stc, "BELNR", ls_belnr )
						dw_it_713.SetItem ( ll_stc, "BUDAT", ls_budat )
						dw_it_713.SetItem ( ll_stc, "WRBTR", ls_wrbtr )
						dw_it_713.SetItem ( ll_stc, "AVLAMT", ls_avlamt )
						dw_it_713.SetItem ( ll_stc, "WAERS", ls_waers )
						dw_it_713.SetItem ( ll_stc, "SGTXT", ls_sgtxt )
						
				Next
			Else
				//
				e_message.text = "내역이 없습니다.";
				Return
		End If
		//리턴 순서를 보장 할 수 없기 때문에, 1건씩 처리 필요.
		ltablerows.DeleteRow(1);
	Else
		MessageBox("R/3 RFC 전송 실패", String(ltable.Exception))
		Return;
End If;

end event

type s_bankn from singlelineedit within w_zfi_if_re_020
integer x = 974
integer y = 640
integer width = 457
integer height = 76
integer taborder = 20
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
string text = "630009519777"
borderstyle borderstyle = styleraised!
end type

type st_6 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 640
integer width = 882
integer height = 76
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "계좌번호"
boolean border = true
borderstyle borderstyle = styleraised!
boolean focusrectangle = false
end type

type st_5 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 456
integer width = 526
integer height = 68
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "Cell (IT_712)"
boolean focusrectangle = false
end type

type st_4 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 280
integer width = 882
integer height = 76
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "입금일"
boolean border = true
borderstyle borderstyle = styleraised!
boolean focusrectangle = false
end type

type i_bukrs from singlelineedit within w_zfi_if_re_020
integer x = 974
integer y = 180
integer width = 457
integer height = 76
integer taborder = 10
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
boolean enabled = false
string text = "3300"
borderstyle borderstyle = styleraised!
end type

type st_3 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 180
integer width = 882
integer height = 76
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "회사코드"
boolean border = true
borderstyle borderstyle = styleraised!
boolean focusrectangle = false
end type

type st_2 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 84
integer width = 421
integer height = 68
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "exports"
boolean focusrectangle = false
end type

type st_1 from statictext within w_zfi_if_re_020
integer x = 91
integer y = 548
integer width = 882
integer height = 76
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
long backcolor = 67108864
string text = "은행번호"
boolean border = true
borderstyle borderstyle = styleraised!
boolean focusrectangle = false
end type

type s_lisgc from singlelineedit within w_zfi_if_re_020
integer x = 974
integer y = 548
integer width = 457
integer height = 76
integer taborder = 10
integer textsize = -10
integer weight = 400
fontcharset fontcharset = hangeul!
fontpitch fontpitch = variable!
fontfamily fontfamily = modern!
string facename = "맑은 고딕"
long textcolor = 33554432
string text = "05"
borderstyle borderstyle = styleraised!
end type

