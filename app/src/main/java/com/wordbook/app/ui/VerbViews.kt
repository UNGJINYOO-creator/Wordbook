package com.wordbook.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wordbook.app.data.IrregularVerbs
import com.wordbook.app.data.Word

private val RightGreen = Color(0xFF2E7D32)
private val WrongRed = Color(0xFFC62828)

/** 현재 / 과거 / 과거분사 in three boxes; a form not shown yet is "?". */
@Composable
fun VerbForms(verb: IrregularVerbs.Verb, shown: Int, scale: Float = 1f, marks: List<Boolean?> = listOf(null, null, null)) {
    val forms = listOf("현재" to verb.base, "과거" to verb.pastShown, "과거분사" to verb.ppShown)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        forms.forEachIndexed { i, (label, form) ->
            val open = i <= shown
            val mark = marks.getOrNull(i)
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                    .background(if (open) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(label, fontSize = 12.sp * scale, color = MaterialTheme.colorScheme.outline)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (open) form.replace("/", "/\n") else "?",
                    fontSize = (if (form.length > 8) 17.sp else 21.sp) * scale,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = when (mark) { true -> RightGreen; false -> WrongRed; null -> Color.Unspecified },
                )
            }
        }
    }
}

/** The pattern group and the verb's own tip, shown once every form is open. */
@Composable
fun VerbGroupNote(verb: IrregularVerbs.Verb, scale: Float = 1f) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("📦 ${verb.group.label}형 · ${verb.group.rule}", fontSize = 14.sp * scale, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
        if (verb.tip.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text("💡 ${verb.tip}", fontSize = 14.sp * scale, textAlign = TextAlign.Center)
        }
    }
}

/** 3단 카드 face: the present form and meaning; each tap opens 과거, then 과거분사. */
@Composable
fun VerbCardFace(word: Word, verb: IrregularVerbs.Verb, stage: Int, scale: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(verb.base, fontSize = 40.sp * scale, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        PosMeaning(word.pos, word.meaning, fontSize = 20.sp * scale, badgeSize = 14.sp * scale)
        Spacer(Modifier.height(20.dp))
        VerbForms(verb, stage, scale)
        Spacer(Modifier.height(14.dp))
        if (stage >= 2) VerbGroupNote(verb, scale)
        else Text(
            if (stage == 0) "탭하면 과거가 나와요" else "한 번 더 탭하면 과거분사가 나와요",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.outline,
        )
    }
}

/**
 * 빈칸 받아쓰기: only the present form and meaning are shown; the child writes both 과거 and 과거분사,
 * like the school test.
 */
@Composable
fun VerbQuiz(
    word: Word,
    verb: IrregularVerbs.Verb,
    answered: Boolean?,
    onSubmit: (past: String, pp: String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    onActivity: () -> Unit = {},
) {
    var past by remember(word.id) { mutableStateOf("") }
    var pp by remember(word.id) { mutableStateOf("") }
    val first = remember { FocusRequester() }
    val second = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(word.id) { runCatching { first.requestFocus() }; keyboard?.show() }
    val submit = { if (past.isNotBlank() && pp.isNotBlank()) { keyboard?.hide(); onSubmit(past, pp) } }
    val options = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, keyboardType = KeyboardType.Password)

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("과거와 과거분사를 쓰세요", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        Spacer(Modifier.height(6.dp))
        Text(verb.base, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        PosMeaning(word.pos, word.meaning, fontSize = 18.sp, badgeSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        if (answered == null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = past, onValueChange = { past = it.trim(); onActivity() },
                    label = { Text("과거") }, singleLine = true,
                    keyboardOptions = options.copy(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { runCatching { second.requestFocus() } }),
                    textStyle = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).focusRequester(first),
                )
                OutlinedTextField(
                    value = pp, onValueChange = { pp = it.trim(); onActivity() },
                    label = { Text("과거분사") }, singleLine = true,
                    keyboardOptions = options.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    textStyle = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).focusRequester(second),
                )
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton("확인", { submit() }, Modifier.fillMaxWidth(), enabled = past.isNotBlank() && pp.isNotBlank())
        } else {
            val pastOk = IrregularVerbs.matches(past, verb.past)
            val ppOk = IrregularVerbs.matches(pp, verb.pp)
            Text(
                if (answered) "정답! 👏" else "이렇게 썼어요: $past – $pp",
                fontSize = 18.sp, fontWeight = FontWeight.Bold,
                color = if (answered) RightGreen else WrongRed,
            )
            Spacer(Modifier.height(10.dp))
            VerbForms(verb, 2, marks = listOf(null, pastOk, ppOk))
            Spacer(Modifier.height(10.dp))
            VerbGroupNote(verb)
            Spacer(Modifier.height(14.dp))
            PrimaryButton("다음", onNext, Modifier.fillMaxWidth())
        }
    }
}
