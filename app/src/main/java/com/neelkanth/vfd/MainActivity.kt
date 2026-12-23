package com.neelkanth.vfd

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.view.ViewGroup
import android.widget.*
import com.google.firebase.auth.FirebaseAuth

data class Param(val code:String, val value:String, val description:String)
data class Drive(val brand:String, val model:String, val application:String, val params:List<Param>)

class MainActivity : Activity() {
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val drives = listOf(
        Drive("ABB","ACS380","Hoist / Crane", listOf(
            Param("96.06","Factory reset","Restore defaults – verify exact reset procedure in ABB manual"),
            Param("99.04","Vector","Motor control mode"),
            Param("99.06","Motor nameplate A","Rated motor current"),
            Param("99.07","Motor nameplate V","Rated motor voltage"),
            Param("99.08","Motor nameplate Hz","Rated motor frequency"),
            Param("99.09","Motor nameplate RPM","Rated motor speed"),
            Param("99.10","Motor nameplate kW","Rated motor power"),
            Param("20.01","3","Start forward / reverse"),
            Param("10.24","22 (verify)","Mechanical brake control / RO1"),
            Param("21.01","2","Vector start mode"),
            Param("22.22","2","DI1 constant speed select"),
            Param("22.23","3","DI2 constant speed select"),
            Param("22.24","4","DI3 constant speed select"),
            Param("23.12","1 sec","Acceleration 1"),
            Param("23.13","1 sec","Deceleration 1")
        )),
        Drive("Yaskawa","GA700","Hoist / CT-LT", listOf(
            Param("A1-02","2","Control method"), Param("B1-01","0","Reference selection"),
            Param("C1-01","3","Acceleration time"), Param("C1-02","3","Deceleration time"),
            Param("C3-04","1","Slip gain"), Param("D1-01","50","Frequency reference 1"),
            Param("D1-02","15","Speed reference 2"), Param("E1-01","415","Input voltage"),
            Param("E1-04","50","Maximum output frequency"), Param("E1-05","415","Maximum voltage"),
            Param("E1-06","50","Base frequency"), Param("E2-01","Motor nameplate A","Motor rated current"),
            Param("H1-05","0","Brake feedback S5 – bypass note in supplied sheet"),
            Param("H2-01","21","M1-M2 brake contactor assignment"),
            Param("L8-05","1","Input phase loss"), Param("L8-07","1","Output phase loss"),
            Param("S1-54","1","Enable brake command")
        )),
        Drive("Schneider","ATV310","CT / LT", listOf(
            Param("301","50 Hz IEC","Standard motor frequency"), Param("401","Terminal","Reference channel 1"),
            Param("501.0","1 or 3 sec","Acceleration"), Param("501.1","1 or 2 sec","Deceleration"),
            Param("512.0","5 Hz","Low speed"), Param("512.2","50 Hz","High speed"),
            Param("100","00","Macro configuration"), Param("202","00","2-wire control"),
            Param("205","02","R1 assignment – Drive run"), Param("302","Nameplate kW","Motor power"),
            Param("304","Nameplate V","Motor voltage"), Param("305","Nameplate A","Motor current"),
            Param("306","Nameplate Hz","Motor frequency"), Param("307","Nameplate RPM","Motor speed"),
            Param("318","01","Auto tuning command – verify before use")
        )),
        Drive("Schneider","ATV320","M.H / A.H Hoist", listOf(
            Param("LAC","EPR","Access level"), Param("CFG","HST","Hoisting macro"),
            Param("ACC","1 or 3 sec","Acceleration"), Param("DEC","1 or 2 sec","Deceleration"),
            Param("LSP","5 Hz","Low speed"), Param("HSP","50 Hz","High speed"),
            Param("ITH","Motor current × 1.2/1.5","Thermal current – supplied sheet notes post-load test ×1.1"),
            Param("BFR","50 Hz","Standard motor frequency"), Param("NPR","Nameplate kW","Rated motor power"),
            Param("UNS","Nameplate V","Rated motor voltage"), Param("NCR","Nameplate A","Rated motor current"),
            Param("FRS","Nameplate Hz","Rated motor frequency"), Param("NSP","Nameplate RPM","Rated motor speed"),
            Param("TUN","YES","Auto tuning"), Param("TUS","DONE","Auto tuning status")
        )),
        Drive("Schneider","ATV340","M.H Heavy Duty", listOf(
            Param("Reference","See supplied workbook","The uploaded sheet contains a model heading only; add verified settings from manual")
        )),
        Drive("Schneider","ATV71","Hoist", listOf(
            Param("LAC","Expert","Access level"), Param("CFG","Hoisting","Macro configuration"),
            Param("ACC","1 sec","Acceleration"), Param("DEC","1 sec","Deceleration"),
            Param("LSP","5","Low speed"), Param("HSP","50.0 Hz","High speed"),
            Param("ITH","Motor current × 1.5","Motor thermal current – verify against motor/drive"),
            Param("CLI","61.5 (sheet value)","Current limit – adjust to application"),
            Param("BFR","50 Hz","Standard motor frequency"), Param("NPR","Nameplate kW","Rated motor power"),
            Param("UNS","Nameplate V","Rated motor voltage"), Param("NCR","Nameplate A","Rated motor current"),
            Param("FRS","50 Hz","Rated motor frequency"), Param("NSP","Nameplate RPM","Rated motor speed"),
            Param("TFR","50 Hz / FVC note 55 Hz","Maximum frequency"), Param("TUN","YES","Auto tuning"),
            Param("CTT","SVC / FVC","Motor control type – encoder procedure required for FVC")
        )),
        Drive("Yaskawa","V1000","CT / LT", listOf(
            Param("B1-01","0","Reference selection"), Param("C1-01","3","Acceleration time"),
            Param("C1-02","3","Deceleration time"), Param("C6-01","0","Heavy duty selection"),
            Param("D1-01","50","Frequency reference 1"), Param("D1-02","15","Frequency reference 2"),
            Param("D1-03","15","Frequency reference 3"), Param("E1-01","415","Input voltage"),
            Param("E1-04","50","Maximum output frequency"), Param("E1-05","415","Maximum voltage"),
            Param("E1-06","50","Base frequency"), Param("E2-01","Motor nameplate A","Motor rated current"),
            Param("H2-01","0","Brake relay MA-MC terminal"), Param("L3-04","0","Enable braking resistor")
        ))
    )

    private lateinit var listBox: LinearLayout
    private lateinit var modelSpinner: Spinner
    private lateinit var searchBox: EditText
    private var selected = drives[0]
    private var visibleParams: List<Param> = selected.params

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSplash()
    }

    private fun showSplash() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFF050609.toInt())
        }
        val mark = logoView(240)
        mark.alpha = 0f
        mark.scaleX = 0.75f
        mark.scaleY = 0.75f
        root.addView(mark, LinearLayout.LayoutParams(260, 260))
        val brand = TextView(this).apply {
            text = "HARYVO"
            textSize = 34f
            letterSpacing = 0.18f
            gravity = android.view.Gravity.CENTER
            setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD))
            setTextColor(0xFFFFFFFF.toInt())
            alpha = 0f
        }
        root.addView(brand)
        root.addView(TextView(this).apply {
            text = "UNIVERSAL VFD PROGRAMMER"
            textSize = 12f
            letterSpacing = 0.15f
            gravity = android.view.Gravity.CENTER
            setTextColor(0xFFFFC928.toInt())
            setPadding(0, 8, 0, 0)
        })
        setContentView(root)
        val anim = android.animation.AnimatorSet()
        anim.playTogether(
            android.animation.ObjectAnimator.ofFloat(mark, "alpha", 0f, 1f),
            android.animation.ObjectAnimator.ofFloat(mark, "scaleX", 0.75f, 1f),
            android.animation.ObjectAnimator.ofFloat(mark, "scaleY", 0.75f, 1f),
            android.animation.ObjectAnimator.ofFloat(brand, "alpha", 0f, 1f)
        )
        anim.duration = 1100
        anim.interpolator = android.view.animation.DecelerateInterpolator()
        anim.start()
        android.os.Handler(mainLooper).postDelayed({ if (!isFinishing) showLogin() }, 2100)
    }

    private fun showLogin() {
        window.statusBarColor = 0xFF08090D.toInt()
        window.navigationBarColor = 0xFF08090D.toInt()
        if (android.os.Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(true)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setBackgroundColor(0xFF08090D.toInt())
            isVerticalScrollBarEnabled = false
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(18), dp(24), dp(24))
            setBackgroundColor(0xFF08090D.toInt())
        }
        scroll.addView(root, ScrollView.LayoutParams(-1, -2))

        val brandMark = logoView(96)
        root.addView(brandMark, LinearLayout.LayoutParams(dp(104), dp(104)).apply { bottomMargin = dp(10) })
        root.addView(TextView(this).apply {
            text = "HARYVO"
            textSize = 29f
            letterSpacing = 0.16f
            setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD))
            gravity = android.view.Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        })
        root.addView(TextView(this).apply {
            text = "UNIVERSAL VFD PROGRAMMER"
            textSize = 12f
            letterSpacing = 0.10f
            gravity = android.view.Gravity.CENTER
            setTextColor(0xFFFFC928.toInt())
            setPadding(0, dp(4), 0, dp(24))
        })
        root.addView(TextView(this).apply {
            text = "WELCOME BACK"
            textSize = 19f
            setTypeface(null, Typeface.BOLD)
            gravity = android.view.Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Sign in with your registered email and password"
            textSize = 13f
            gravity = android.view.Gravity.CENTER
            setTextColor(0xFF9BA3AF.toInt())
            setPadding(0, dp(6), 0, dp(18))
        })

        val email = EditText(this).apply {
            hint = "Email address"
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_NEXT
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF858B98.toInt())
            textSize = 16f
            background = getDrawable(R.drawable.login_input_bg)
            setPadding(dp(16), dp(10), dp(16), dp(10))
        }
        root.addView(email, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(12) })

        val field = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            background = getDrawable(R.drawable.login_input_bg)
            setPadding(dp(14), dp(2), dp(12), dp(2))
        }
        val password = EditText(this).apply {
            hint = "Password"
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF858B98.toInt())
            textSize = 16f
            background = null
            setPadding(dp(4), dp(10), dp(4), dp(10))
        }
        field.addView(password, LinearLayout.LayoutParams(0, dp(52), 1f))
        val showHide = TextView(this).apply {
            text = "SHOW"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFFFFC928.toInt())
            setPadding(dp(12), dp(14), dp(4), dp(14))
            setOnClickListener {
                val visible = (password.inputType and android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) != 0
                password.inputType = if (visible) android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD else android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                text = if (visible) "SHOW" else "HIDE"
                password.setSelection(password.text.length)
            }
        }
        field.addView(showHide)
        root.addView(field, LinearLayout.LayoutParams(-1, dp(56)).apply { bottomMargin = dp(16) })

        val unlock = Button(this).apply {
            text = "SIGN IN"
            isAllCaps = false
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF111111.toInt())
            background = getDrawable(R.drawable.login_button_bg)
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                backgroundTintList = null
                stateListAnimator = null
            }
            minHeight = dp(52)
            minimumHeight = dp(52)
            includeFontPadding = false
            setOnClickListener {
                val user = email.text.toString().trim()
                val pass = password.text.toString()
                if (user.isBlank() || pass.isBlank()) {
                    Toast.makeText(this@MainActivity, "Enter your email and password", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                isEnabled = false
                firebaseAuth.signInWithEmailAndPassword(user, pass)
                    .addOnCompleteListener { task ->
                        isEnabled = true
                        if (task.isSuccessful && firebaseAuth.currentUser != null) {
                            showMainApp()
                        } else {
                            password.text.clear()
                            Toast.makeText(this@MainActivity,
                                task.exception?.localizedMessage ?: "Login failed. Check account and password.",
                                Toast.LENGTH_LONG).show()
                        }
                    }
            }
        }
        root.addView(unlock, LinearLayout.LayoutParams(-1, dp(54)))

        root.addView(TextView(this).apply {
            text = "Forgot password?"
            textSize = 14f
            gravity = android.view.Gravity.END
            setTextColor(0xFFFFC928.toInt())
            setPadding(0, dp(14), 0, dp(8))
            setOnClickListener {
                val address = email.text.toString().trim()
                if (address.isBlank()) {
                    Toast.makeText(this@MainActivity, "Enter your registered email first", Toast.LENGTH_LONG).show()
                } else {
                    firebaseAuth.sendPasswordResetEmail(address).addOnCompleteListener { task ->
                        Toast.makeText(this@MainActivity,
                            if (task.isSuccessful) "Password reset email sent" else (task.exception?.localizedMessage ?: "Unable to send reset email"),
                            Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
        root.addView(TextView(this).apply {
            text = "SECURE ACCESS  •  HARYVO"
            textSize = 10f
            letterSpacing = 0.12f
            gravity = android.view.Gravity.CENTER
            setTextColor(0xFF737987.toInt())
            setPadding(0, dp(18), 0, dp(10))
        })
        setContentView(scroll)
    }

    private fun logoView(heightDp: Int): android.view.View {
        return object : android.view.View(this) {
            private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(canvas: android.graphics.Canvas) {
                super.onDraw(canvas)
                val w = width.toFloat(); val h = height.toFloat()
                canvas.drawColor(0xFF080808.toInt())
                p.style = android.graphics.Paint.Style.STROKE
                p.strokeWidth = 5f
                p.color = 0xFFFFC928.toInt()
                canvas.drawRoundRect(12f, 12f, w-12f, h-12f, 36f, 36f, p)
                p.style = android.graphics.Paint.Style.FILL
                p.textAlign = android.graphics.Paint.Align.CENTER
                p.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
                p.textSize = h*0.38f
                p.color = 0xFFFFFFFF.toInt()
                canvas.drawText("H", w/2f, h*0.53f, p)
                p.color = 0xFFFFC928.toInt()
                p.textSize = h*0.10f
                canvas.drawText("HARYVO", w/2f, h*0.76f, p)
                p.style = android.graphics.Paint.Style.STROKE
                p.strokeWidth = 4f
                val cx=w/2f; val cy=h*0.25f
                canvas.drawArc(cx-38f,cy-20f,cx+38f,cy+56f,205f,130f,false,p)
                canvas.drawArc(cx-26f,cy-8f,cx+26f,cy+44f,205f,130f,false,p)
                canvas.drawArc(cx-12f,cy+5f,cx+12f,cy+29f,205f,130f,false,p)
                p.style = android.graphics.Paint.Style.FILL
                canvas.drawCircle(cx,cy+25f,5f,p)
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun showMainApp() {
        val bg = 0xFF080D16.toInt()
        val surface = 0xFF121C2B.toInt()
        val gold = 0xFFFFC928.toInt()
        val white = 0xFFF4F7FB.toInt()
        val muted = 0xFF9AA9BC.toInt()
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(16),dp(12),dp(16),dp(10)); setBackgroundColor(bg); fitsSystemWindows=true }
        window.statusBarColor = bg
        window.navigationBarColor = bg
        if (android.os.Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(true)
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        val header = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=android.view.Gravity.CENTER_VERTICAL; setPadding(0,dp(8),0,dp(20)) }
        header.addView(logoView(54), LinearLayout.LayoutParams(dp(58),dp(58)))
        val brand = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(12),0,0,0) }
        brand.addView(TextView(this).apply { text="HARYVO"; textSize=23f; letterSpacing=0.12f; setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD)); setTextColor(white) })
        brand.addView(TextView(this).apply { text="UNIVERSAL VFD PROGRAMMER"; textSize=10f; letterSpacing=0.08f; setTextColor(gold) })
        header.addView(brand)
        content.addView(header)
        content.addView(TextView(this).apply {
            text="⚙  DRIVE SETUP"
            textSize=13f; letterSpacing=0.1f; setTypeface(null,Typeface.BOLD)
            setTextColor(gold); setPadding(0,dp(6),0,dp(10))
        })
        modelSpinner = Spinner(this).apply {
            val driveAdapter = object : BaseAdapter() {
                override fun getCount() = drives.size
                override fun getItem(position: Int) = drives[position]
                override fun getItemId(position: Int) = position.toLong()
                private fun makeItem(position: Int, dropdown: Boolean): android.view.View {
                    val item = drives[position]
                    val row = LinearLayout(this@MainActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = android.view.Gravity.CENTER_VERTICAL
                        setPadding(dp(14), dp(10), dp(14), dp(10))
                        background = android.graphics.drawable.GradientDrawable().apply {
                            setColor(0xFF121C2B.toInt())
                            cornerRadius = dp(12).toFloat()
                            setStroke(dp(1), 0xFF34445A.toInt())
                        }
                    }
                    row.addView(TextView(this@MainActivity).apply {
                        text = "⚡"; textSize = 20f; setTextColor(0xFFFFC928.toInt())
                        gravity = android.view.Gravity.CENTER
                    }, LinearLayout.LayoutParams(dp(36), dp(40)))
                    val labels = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8),0,0,0) }
                    labels.addView(TextView(this@MainActivity).apply {
                        text = "${item.brand}  ${item.model}"
                        textSize = 15f; setTypeface(null, Typeface.BOLD); setTextColor(0xFFF4F7FB.toInt())
                    })
                    labels.addView(TextView(this@MainActivity).apply {
                        text = item.application; textSize = 11f; setTextColor(0xFF9AA9BC.toInt())
                    })
                    row.addView(labels, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    if (!dropdown) row.addView(TextView(this@MainActivity).apply {
                        text = "▾"; textSize = 22f; setTextColor(0xFFFFC928.toInt())
                        gravity = android.view.Gravity.CENTER
                    })
                    return row
                }
                override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup?) = makeItem(position, false)
                override fun getDropDownView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup?) = makeItem(position, true)
            }
            adapter = driveAdapter
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xFF121C2B.toInt()); cornerRadius = dp(14).toFloat()
                setStroke(dp(1), 0xFFFFC928.toInt())
            }
            dropDownVerticalOffset = dp(6)
        }
        content.addView(modelSpinner,LinearLayout.LayoutParams(-1,dp(68)))
        searchBox = EditText(this).apply {
            hint="Search parameter code or description"; setSingleLine(true); textSize=14f; setPadding(14,8,14,8)
            setTextColor(white); setHintTextColor(muted)
            background=android.graphics.drawable.GradientDrawable().apply { setColor(surface); cornerRadius=16f; setStroke(1,0xFF34445A.toInt()) }
        }
        content.addView(searchBox,LinearLayout.LayoutParams(-1,dp(50)).apply { topMargin=dp(10); bottomMargin=dp(14) })
        fun makeButton(label:String, sub:String, fn:()->Unit) = Button(this).apply {
            text="$label\n$sub"; isAllCaps=false; textSize=12f; setTypeface(null,Typeface.BOLD); setTextColor(white)
            gravity=android.view.Gravity.CENTER
            minHeight=0; minimumHeight=0; includeFontPadding=false
            setLineSpacing(dp(3).toFloat(),1f); setPadding(dp(8),dp(10),dp(8),dp(10)); stateListAnimator=null
            background=android.graphics.drawable.GradientDrawable().apply { setColor(surface); cornerRadius=18f; setStroke(1,0xFF34445A.toInt()) }
            setOnClickListener { fn() }
        }
        fun addRow(a:Button,b:Button) {
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
            row.addView(a,LinearLayout.LayoutParams(0,dp(76),1f))
            row.addView(b,LinearLayout.LayoutParams(0,dp(76),1f).apply { leftMargin=dp(8) })
            content.addView(row,LinearLayout.LayoutParams(-1,dp(84)).apply { bottomMargin=dp(8) })
        }
        addRow(makeButton("SAVE / COPY","Parameter backup") { copyBackup() },
            makeButton("CRANE FOLDERS","Saved records") { CraneBackupFolders(this).show { Pair(selected.brand+" "+selected.model,backupText()) } })
        addRow(makeButton("MANUAL","Find official manual") { openManual() },
            makeButton("COMPARE","Saved backup compare") { Toast.makeText(this,"Live drive compare is not connected yet.",Toast.LENGTH_LONG).show() })
        content.addView(TextView(this).apply { text="ENGINEERING TOOLS"; textSize=12f; letterSpacing=0.1f; setTypeface(null,Typeface.BOLD); setTextColor(gold); setPadding(0,dp(12),0,dp(10)) })
        addRow(makeButton("MOTOR CALCULATOR","HP • kW • RPM") { HaryvoTools.motorCalculator(this) },
            makeButton("FAULT LIBRARY","Starter fault guide") { HaryvoTools.faultLibrary(this) })
        addRow(makeButton("ELECTRICAL TOOLS","3-phase current") { HaryvoTools.electricalCalculator(this) },
            makeButton("INSPECTION","Crane checklist & report") { VfdAdvancedModules(this).inspection() })
        addRow(makeButton("ALL DRIVES","SR.No & deep details") { VfdAdvancedModules(this).allDrives() },
            makeButton("DBR SELECTION","Drive SR.No → DBR calculation") { VfdAdvancedModules(this).dbrSelection() })
        addRow(makeButton("SETTINGS","App preferences & language") { VfdAdvancedModules(this).settings() },
            makeButton("DRIVE MANUAL","Open official model manual search") { openManual() })
        addRow(makeButton("HARYVO FULL SUITE","Projects • Manuals • Library • QR • Users") { HaryvoSuiteModules(this).openSuite() },
            makeButton("PROJECT / CRANE","Customer • SR No. • Status") { HaryvoSuiteModules(this).openSuite() })
        content.addView(TextView(this).apply {
            text="REFERENCE DATA ONLY • Verify settings against the exact drive model, firmware and manufacturer manual before applying."
            textSize=12f; setTextColor(0xFFFFC5BC.toInt()); setPadding(dp(14),dp(12),dp(14),dp(14))
            background=android.graphics.drawable.GradientDrawable().apply { setColor(0xFF2A1A20.toInt()); cornerRadius=12f }
        })
        content.addView(TextView(this).apply { text="PARAMETER RESULTS"; textSize=12f; letterSpacing=0.08f; setTypeface(null,Typeface.BOLD); setTextColor(gold); setPadding(0,dp(18),0,dp(10)) })
        listBox=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        content.addView(listBox)
        scroll.addView(content)
        root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
        modelSpinner.onItemSelectedListener=object:AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent:AdapterView<*>?) {}
            override fun onItemSelected(parent:AdapterView<*>?,view:android.view.View?,position:Int,id:Long) { selected=drives[position]; render() }
        }
        searchBox.addTextChangedListener(object:android.text.TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) { render() }
            override fun afterTextChanged(s:android.text.Editable?) {}
        })
        render()
    }

    private fun render() {
        listBox.removeAllViews()
        visibleParams = selected.params.filter { (it.code+" "+it.description+" "+it.value).contains(searchBox.text.toString(),true) }
        visibleParams.forEach { p ->
            val card = TextView(this).apply {
                text="${p.code}     VALUE: ${p.value}\n${p.description}"
                textSize=14f; setTextColor(0xFFE7EDF6.toInt()); setPadding(dp(16),dp(14),dp(16),dp(14))
                setLineSpacing(dp(3).toFloat(),1f)
                background=android.graphics.drawable.GradientDrawable().apply { setColor(0xFF121C2B.toInt()); cornerRadius=dp(14).toFloat(); setStroke(dp(1),0xFF34445A.toInt()) }
            }
            val lp=LinearLayout.LayoutParams(-1,ViewGroup.LayoutParams.WRAP_CONTENT); lp.setMargins(0,dp(5),0,dp(5))
            listBox.addView(card,lp)
        }
        if(visibleParams.isEmpty()) listBox.addView(TextView(this).apply { text="No matching parameter"; setPadding(12,12,12,12) })
    }

    private fun backupText():String = buildString {
        append("Universal VFD Programmer Backup\nDrive: ${selected.brand} ${selected.model}\nApplication: ${selected.application}\n\n")
        visibleParams.forEach { append("${it.code},${it.value},${it.description}\n") }
    }
    private fun copyBackup() {
        val text=backupText()
        val cm=getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("VFD parameter backup",text))
        val intent=Intent(Intent.ACTION_SEND).apply { type="text/plain"; putExtra(Intent.EXTRA_SUBJECT,"VFD Backup ${selected.model}"); putExtra(Intent.EXTRA_TEXT,text) }
        startActivity(Intent.createChooser(intent,"Save or share parameter backup"))
    }
    private fun openManual() {
        val q=Uri.encode("${selected.brand} ${selected.model} official programming manual PDF")
        startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com/search?q=$q")))
    }
}
