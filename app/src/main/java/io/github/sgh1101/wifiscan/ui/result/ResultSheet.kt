package io.github.sgh1101.wifiscan.ui.result

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.core.PasswordIssue
import io.github.sgh1101.wifiscan.core.SecurityType
import io.github.sgh1101.wifiscan.core.SsidCandidate
import io.github.sgh1101.wifiscan.core.SsidIssue
import io.github.sgh1101.wifiscan.core.WifiRules
import io.github.sgh1101.wifiscan.ui.scan.ResultDraft
import io.github.sgh1101.wifiscan.ui.theme.PasswordTextStyle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 아래에서 올라오는 결과 카드.
 * 이름/비번 확인·수정, 2.4G/5G 후보, 인식된 글자로 다시 지정, 보안 방식(고급), [연결하기].
 */
@Composable
fun BoxScope.ResultSheet(
    draft: ResultDraft?,
    onDismiss: () -> Unit,
    onSsidChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSecurityChange: (SecurityType) -> Unit,
    onConnect: () -> Unit,
    connecting: Boolean = false,
) {
    // 닫히는 애니메이션 동안에도 마지막 내용을 보여주려고 기억해 둬요.
    val lastDraft = remember { mutableStateOf<ResultDraft?>(null) }
    SideEffect { if (draft != null) lastDraft.value = draft }
    val shown = draft ?: lastDraft.value
    val visible = draft != null

    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )
    }

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
    ) {
        if (shown != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 24.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                SheetSurface(
                    draft = shown,
                    onDismiss = onDismiss,
                    onSsidChange = onSsidChange,
                    onPasswordChange = onPasswordChange,
                    onSecurityChange = onSecurityChange,
                    onConnect = onConnect,
                    connecting = connecting,
                )
            }
        }
    }
}

@Composable
private fun SheetSurface(
    draft: ResultDraft,
    onDismiss: () -> Unit,
    onSsidChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSecurityChange: (SecurityType) -> Unit,
    onConnect: () -> Unit,
    connecting: Boolean,
) {
    val scope = rememberCoroutineScope()
    val dragOffset = remember { Animatable(0f) }
    LaunchedEffect(draft.id) { dragOffset.snapTo(0f) }

    val canConnect = WifiRules.isValid(draft.ssid, draft.password, draft.security) && !connecting

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(0, dragOffset.value.roundToInt()) },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .imePadding(),
        ) {
            // 손잡이: 아래로 끌어내리면 닫혀요.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            scope.launch { dragOffset.snapTo((dragOffset.value + delta).coerceAtLeast(0f)) }
                        },
                        onDragStopped = { velocity ->
                            if (dragOffset.value > 160f || velocity > 1800f) onDismiss() else dragOffset.animateTo(0f)
                        },
                    )
                    .padding(top = 12.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outline),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
            ) {
                SheetContent(draft, onSsidChange, onPasswordChange, onSecurityChange)
            }

            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 8.dp)) {
                Button(
                    onClick = onConnect,
                    enabled = canConnect,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) {
                    Text(stringResource(R.string.connect), style = MaterialTheme.typography.labelLarge)
                }
                TextButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(stringResource(R.string.rescan))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SheetContent(
    draft: ResultDraft,
    onSsidChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSecurityChange: (SecurityType) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var showPassword by remember(draft.id) { mutableStateOf(false) }
    var advancedOpen by remember(draft.id) { mutableStateOf(draft.security != SecurityType.WPA2) }

    Text(
        text = stringResource(if (draft.complete) R.string.result_title_found else R.string.result_title_pick),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = stringResource(if (draft.complete) R.string.result_subtitle_found else R.string.result_subtitle_pick),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(20.dp))

    // 2.4G / 5G 처럼 이름이 여러 개면 후보로 보여줘요.
    if (draft.ssidCandidates.size >= 2) {
        SectionLabel(stringResource(R.string.ssid_candidates))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            draft.ssidCandidates.forEach { candidate ->
                SsidCandidateChip(
                    candidate = candidate,
                    selected = candidate.ssid == draft.ssid,
                    onClick = { onSsidChange(candidate.ssid) },
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    val ssidIssue = WifiRules.ssidIssue(draft.ssid)
    OutlinedTextField(
        value = draft.ssid,
        onValueChange = onSsidChange,
        label = { Text(stringResource(R.string.field_ssid)) },
        singleLine = true,
        isError = ssidIssue == SsidIssue.TOO_LONG,
        supportingText = if (ssidIssue == SsidIssue.TOO_LONG) {
            { Text(stringResource(R.string.error_ssid_too_long)) }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )

    if (draft.security != SecurityType.OPEN) {
        Spacer(Modifier.height(12.dp))
        val passwordIssue = WifiRules.passwordIssue(draft.password, draft.security)
        val issueText = when (passwordIssue) {
            PasswordIssue.TOO_SHORT -> stringResource(
                R.string.error_password_too_short,
                WifiRules.minLength(draft.security),
                draft.password.length,
            )
            PasswordIssue.TOO_LONG -> stringResource(R.string.error_password_too_long)
            PasswordIssue.NOT_ASCII -> stringResource(R.string.error_password_not_ascii)
            PasswordIssue.EMPTY, null -> null
        }
        OutlinedTextField(
            value = draft.password,
            onValueChange = onPasswordChange,
            label = { Text(stringResource(R.string.field_password)) },
            singleLine = true,
            textStyle = PasswordTextStyle.copy(color = MaterialTheme.colorScheme.onSurface),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        painter = painterResource(if (showPassword) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                        contentDescription = stringResource(
                            if (showPassword) R.string.cd_hide_password else R.string.cd_show_password,
                        ),
                    )
                }
            },
            isError = issueText != null,
            supportingText = if (issueText != null) {
                { Text(issueText) }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        ConfusableHint(
            password = draft.password,
            revealed = showPassword,
            onReveal = { showPassword = true },
            onPasswordChange = onPasswordChange,
        )
    } else {
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.open_network_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    // 잘못 읽었을 때: 인식된 글자를 탭해서 이름/비번으로 다시 지정
    if (draft.tokens.isNotEmpty()) {
        Spacer(Modifier.height(20.dp))
        SectionLabel(stringResource(R.string.tokens_title))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            draft.tokens.forEach { token ->
                TokenChip(
                    text = token,
                    onAssignSsid = { onSsidChange(token) },
                    onAssignPassword = { onPasswordChange(token) },
                )
            }
        }
    }

    // 고급: 보안 방식 (기본 WPA2)
    Spacer(Modifier.height(16.dp))
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable { advancedOpen = !advancedOpen }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.advanced),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Icon(
            painter = painterResource(R.drawable.ic_expand_more),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rotate(if (advancedOpen) 180f else 0f),
        )
    }
    AnimatedVisibility(visible = advancedOpen, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
        Column(Modifier.padding(top = 4.dp)) {
            SectionLabel(stringResource(R.string.security_title))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SecurityType.entries.forEach { type ->
                    SelectablePill(
                        text = stringResource(
                            when (type) {
                                SecurityType.WPA2 -> R.string.security_wpa2
                                SecurityType.WPA3 -> R.string.security_wpa3
                                SecurityType.OPEN -> R.string.security_open
                            },
                        ),
                        selected = draft.security == type,
                        onClick = { onSecurityChange(type) },
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
)

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun SsidCandidateChip(candidate: SsidCandidate, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else colors.primaryContainer,
        contentColor = if (selected) colors.onPrimary else colors.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            candidate.band?.let { band ->
                Text(
                    text = band.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) colors.primary else colors.onPrimary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) colors.onPrimary else colors.primary)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = candidate.ssid,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TokenChip(text: String, onAssignSsid: () -> Unit, onAssignPassword: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    Box {
        Surface(
            onClick = { menuOpen = true },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.assign_ssid)) },
                onClick = {
                    menuOpen = false
                    onAssignSsid()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.assign_password)) },
                onClick = {
                    menuOpen = false
                    onAssignPassword()
                },
            )
        }
    }
}

@Composable
private fun SelectablePill(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surface,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
        border = if (selected) null else BorderStroke(1.dp, colors.outline),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
        )
    }
}
