package me.rerere.rikkahub.ui.pages.setting

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dokar.sonner.ToastType
import kotlinx.coroutines.launch
import me.rerere.rikkahub.data.ai.BreakerPrompt
import me.rerere.rikkahub.data.datastore.SettingsStore
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.context.LocalToaster
import org.koin.compose.koinInject

/**
 * 「破甲提示词」卡片：
 * - 可自行编辑并保存自定义破甲提示词；保存后严格按自定义内容注入（覆盖内置版本）
 * - 清空并保存即恢复使用内置提示词
 */
@Composable
fun BreakerPromptCard(
    settingsStore: SettingsStore = koinInject(),
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    val settings by settingsStore.settingsFlow.collectAsStateWithLifecycle(
        initialValue = settingsStore.settingsFlow.value,
    )

    var draft by remember(settings.breakerPromptOverride) {
        mutableStateOf(settings.breakerPromptOverride)
    }

    val usingCustom = settings.breakerPromptOverride.isNotBlank()
    val current = if (usingCustom) settings.breakerPromptOverride else BreakerPrompt.prompt(context)

    CardGroup(title = { Text("破甲提示词") }) {
        item(
            headlineContent = { Text(if (usingCustom) "当前：自定义提示词" else "当前：内置提示词") },
            supportingContent = {
                Text(
                    if (usingCustom) {
                        "正在严格按你保存的自定义内容注入（${settings.breakerPromptOverride.length} 字符）。"
                    } else {
                        "使用内置版本（${current.length} 字符）。可在下方编辑并保存为自定义版本。"
                    }
                )
            },
            trailingContent = {
                Switch(
                    checked = usingCustom,
                    onCheckedChange = { on ->
                        if (!on) {
                            draft = ""
                            scope.launch {
                                settingsStore.update { it.copy(breakerPromptOverride = "") }
                            }
                            toaster.show("已切回内置提示词", type = ToastType.Success)
                        }
                    },
                )
            },
        )
        item(
            headlineContent = { Text("编辑破甲提示词") },
            supportingContent = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    label = { Text("留空 = 使用内置版本") },
                    minLines = 5,
                    maxLines = 14,
                )
            },
            trailingContent = {
                TextButton(
                    onClick = {
                        scope.launch {
                            settingsStore.update { it.copy(breakerPromptOverride = draft) }
                        }
                        toaster.show(
                            if (draft.isBlank()) "已保存，使用内置提示词" else "已保存并严格启用（${draft.length} 字符）",
                            type = ToastType.Success,
                        )
                    },
                ) { Text("保存") }
            },
        )
        item(
            onClick = {
                draft = current
                toaster.show("已载入当前内容到编辑框（未保存）", type = ToastType.Success)
            },
            headlineContent = { Text("载入当前内容") },
            supportingContent = { Text("把当前生效的提示词填进编辑框，便于在此基础上修改") },
        )
        item(
            onClick = {
                draft = ""
                scope.launch {
                    settingsStore.update { it.copy(breakerPromptOverride = "") }
                }
                toaster.show("已清空，恢复内置提示词", type = ToastType.Success)
            },
            headlineContent = { Text("恢复内置版本") },
            supportingContent = { Text("清空自定义内容，改用内置提示词") },
        )
    }
}
