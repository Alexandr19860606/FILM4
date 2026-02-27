package com.korelin.film4.view.customviews

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import com.korelin.film4.R

class RatingDonutView @JvmOverloads constructor(
    context: Context,
    attributeSet: AttributeSet? = null
) : View(context, attributeSet) {

    // Овал для рисования сегментов прогресс бара
    private val oval = RectF()

    // Координаты центра View, а также Radius
    private var radius: Float = 0f
    private var centerX: Float = 0f
    private var centerY: Float = 0f

    // Толщина линии прогресса
    private var stroke = 10f

    // Значение прогресса от 0 - 100
    private var progress = 50
    private var animatedProgress = 0  // Для анимации

    // Значения размера текста внутри кольца
    private var scaleSize = 60f

    // Краски для наших фигур
    private lateinit var strokePaint: Paint
    private lateinit var digitPaint: Paint
    private lateinit var circlePaint: Paint

    // Флаг для первого запуска
    private var isFirstDraw = true

    init {
        // Получаем атрибуты и устанавливаем их в соответствующие поля
        val a = context.theme.obtainStyledAttributes(
            attributeSet,
            R.styleable.RatingDonutView,
            0, 0
        )
        try {
            stroke = a.getFloat(R.styleable.RatingDonutView_stroke, stroke)
            progress = a.getInt(R.styleable.RatingDonutView_progress, progress)
            animatedProgress = progress
        } finally {
            a.recycle()
        }
        // Инициализируем первоначальные краски
        initPaint()
    }

    private fun initPaint() {
        // Краска для колец
        strokePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            color = getPaintColor(animatedProgress)
            isAntiAlias = true
        }
        // Краска для цифр
        digitPaint = Paint().apply {
            style = Paint.Style.FILL_AND_STROKE
            strokeWidth = 2f
            setShadowLayer(5f, 0f, 0f, Color.DKGRAY)
            textSize = scaleSize
            typeface = Typeface.SANS_SERIF
            color = getPaintColor(animatedProgress)
            isAntiAlias = true
        }
        // Краска для заднего фона
        circlePaint = Paint().apply {
            style = Paint.Style.FILL
            color = Color.DKGRAY
            isAntiAlias = true
        }
    }

    private fun getPaintColor(progress: Int): Int = when (progress) {
        in 0..25 -> Color.parseColor("#e84258")
        in 26..50 -> Color.parseColor("#fd8060")
        in 51..75 -> Color.parseColor("#fee191")
        else -> Color.parseColor("#b0d8a4")
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        radius = if (width > height) {
            height.div(2f)
        } else {
            width.div(2f)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val chosenWidth = chooseDimension(widthMode, widthSize)
        val chosenHeight = chooseDimension(heightMode, heightSize)

        val minSide = Math.min(chosenWidth, chosenHeight)
        centerX = minSide.div(2f)
        centerY = minSide.div(2f)

        setMeasuredDimension(minSide, minSide)
    }

    private fun chooseDimension(mode: Int, size: Int): Int = when (mode) {
        MeasureSpec.AT_MOST, MeasureSpec.EXACTLY -> size
        else -> 300
    }

    override fun onDraw(canvas: Canvas) {
        // При первом рисовании запускаем анимацию
        if (isFirstDraw) {
            isFirstDraw = false
            startAnimation()
        }

        // Рисуем кольцо и задний фон
        drawRating(canvas)
        // Рисуем цифры
        drawText(canvas)
    }

    private fun drawRating(canvas: Canvas) {
        // Здесь мы можем регулировать размер нашего кольца
        val scale = radius * 0.8f
        // Сохраняем канвас
        canvas.save()
        // Перемещаем нулевые координаты канваса в центр
        canvas.translate(centerX, centerY)
        // Устанавливаем размеры под наш овал
        oval.set(0f - scale, 0f - scale, scale, scale)
        // Рисуем задний фон
        canvas.drawCircle(0f, 0f, radius, circlePaint)
        // Рисуем "арки", из них и будет состоять наше кольцо
        canvas.drawArc(oval, -90f, convertProgressToDegrees(animatedProgress), false, strokePaint)
        // Восстанавливаем канвас
        canvas.restore()
    }

    private fun convertProgressToDegrees(progress: Int): Float = progress * 3.6f

    private fun drawText(canvas: Canvas) {
        // Форматируем текст, чтобы мы выводили дробное число с одной цифрой после точки
        val message = String.format("%.1f", animatedProgress / 10f)
        // Получаем ширину и высоту текста
        val widths = FloatArray(message.length)
        digitPaint.getTextWidths(message, widths)
        var advance = 0f
        for (width in widths) advance += width
        // Рисуем наш текст
        canvas.drawText(message, centerX - advance / 2, centerY + advance / 4, digitPaint)
    }

    fun setProgress(pr: Int) {
        startAnimation(pr)
    }

    // Запуск анимации с целевым значением
    private fun startAnimation(targetProgress: Int = progress) {
        // Создаем анимацию для плавного изменения прогресса
        val animator = ValueAnimator.ofInt(0, targetProgress)
        animator.duration = 1500  // 1.5 секунды
        animator.interpolator = DecelerateInterpolator()

        animator.addUpdateListener { animation ->
            animatedProgress = animation.animatedValue as Int
            initPaint()  // Обновляем цвета в зависимости от прогресса
            invalidate()  // Перерисовываем View
        }

        animator.start()
    }

    // Метод для принудительного обновления без анимации
    fun setProgressImmediate(pr: Int) {
        animatedProgress = pr
        progress = pr
        initPaint()
        invalidate()
    }

    // Сброс анимации
    fun resetAnimation() {
        animatedProgress = 0
        invalidate()
    }
}