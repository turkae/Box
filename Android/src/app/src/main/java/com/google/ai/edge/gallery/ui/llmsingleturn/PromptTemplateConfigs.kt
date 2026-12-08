/*
 * Copyright 2025 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.ai.edge.gallery.ui.llmsingleturn

import androidx.compose.ui.graphics.Brush.Companion.linearGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

enum class PromptTemplateInputEditorType {
  SINGLE_SELECT
}

enum class RewriteToneType(val label: String) {
  FORMAL(label = "Resmi"),
  CASUAL(label = "Gündelik"),
  FRIENDLY(label = "Samimi"),
  POLITE(label = "Kibar"),
  ENTHUSIASTIC(label = "Coşkulu"),
  CONCISE(label = "Öz"),
}

enum class SummarizationType(val label: String) {
  KEY_BULLET_POINT(label = "Ana maddeler (3-5)"),
  SHORT_PARAGRAPH(label = "Kısa paragraf (1-2 cümle)"),
  CONCISE_SUMMARY(label = "Kısa özet (~50 kelime)"),
  HEADLINE_TITLE(label = "Manşet / başlık"),
  ONE_SENTENCE_SUMMARY(label = "Tek cümlelik özet"),
}

enum class LanguageType(val label: String) {
  CPP(label = "C++"),
  JAVA(label = "Java"),
  JAVASCRIPT(label = "JavaScript"),
  KOTLIN(label = "Kotlin"),
  PYTHON(label = "Python"),
  SWIFT(label = "Swift"),
  TYPESCRIPT(label = "TypeScript"),
}

enum class InputEditorLabel(val label: String) {
  TONE(label = "Ton"),
  STYLE(label = "Stil"),
  LANGUAGE(label = "Dil"),
}

open class PromptTemplateInputEditor(
  open val label: String,
  open val type: PromptTemplateInputEditorType,
  open val defaultOption: String = "",
)

/** Single select that shows options in bottom sheet. */
class PromptTemplateSingleSelectInputEditor(
  override val label: String,
  val options: List<String> = listOf(),
  override val defaultOption: String = "",
) :
  PromptTemplateInputEditor(
    label = label,
    type = PromptTemplateInputEditorType.SINGLE_SELECT,
    defaultOption = defaultOption,
  )

data class PromptTemplateConfig(val inputEditors: List<PromptTemplateInputEditor> = listOf())

private val GEMINI_GRADIENT_STYLE =
  SpanStyle(
    brush = linearGradient(colors = listOf(Color(0xFF4285f4), Color(0xFF9b72cb), Color(0xFFd96570)))
  )

@Suppress("ImmutableEnum")
enum class PromptTemplateType(
  val label: String,
  val config: PromptTemplateConfig,
  val genFullPrompt: (userInput: String, inputEditorValues: Map<String, Any>) -> AnnotatedString =
    { _, _ ->
      AnnotatedString("")
    },
  val examplePrompts: List<String> = listOf(),
) {
  FREE_FORM(
    label = "Serbest biçim",
    config = PromptTemplateConfig(),
    genFullPrompt = { userInput, _ -> AnnotatedString(userInput) },
    examplePrompts =
      listOf(
        "20'li yaşlarda arkadaşlık hakkında bir podcast için 3 konu öner.",
        "Temel bir logo tasarım özetinde bulunması gereken ana bölümleri sırala.",
        "Akıllı saat almadan önce göz önünde bulundurulması gereken 3 artı ve 3 eksiyi listele.",
        "Teknolojinin geleceği hakkında kısa ve iyimser bir söz yaz.",
        "Kullanıcıların bitkileri tanımasına yardımcı olan bir mobil uygulama için 3 olası isim üret.",
        "Yapay zeka ile makine öğrenmesi arasındaki farkı 2 cümleyle açıkla.",
        "Güneşte uyuyan bir kedi hakkında basit bir haiku yaz.",
        "Sık kullanılan mutfak malzemeleriyle hazır eriştenin lezzetini artırmanın 3 yolunu listele.",
      ),
  ),
  REWRITE_TONE(
    label = "Tonu yeniden yaz",
    config =
      PromptTemplateConfig(
        inputEditors =
          listOf(
            PromptTemplateSingleSelectInputEditor(
              label = InputEditorLabel.TONE.label,
              options = RewriteToneType.entries.map { it.label },
              defaultOption = RewriteToneType.FORMAL.label,
            )
          )
      ),
    genFullPrompt = { userInput, inputEditorValues ->
      val tone = inputEditorValues[InputEditorLabel.TONE.label] as String
      buildAnnotatedString {
        withStyle(GEMINI_GRADIENT_STYLE) {
          append("Aşağıdaki metni ${tone.lowercase()} bir tonla yeniden yaz: ")
        }
        append(userInput)
      }
    },
    examplePrompts =
      listOf(
        "Selam ekip, herkese yarın saat 10'daki toplantıyı hatırlatmak istedim. Orada olun!",
        "Yeni yazılım güncellememiz birçok hata düzeltmesi ve performans iyileştirmesi içeriyor.",
        "Hava kötü olduğu için etkinliği ertelemeye karar verdik.",
        "İncelemeniz için talep edilen belgeler ekte sunulmuştur.",
        "Ekibe hoş geldin. Uyum materyallerini incele.",
      ),
  ),
  SUMMARIZE_TEXT(
    label = "Metni özetle",
    config =
      PromptTemplateConfig(
        inputEditors =
          listOf(
            PromptTemplateSingleSelectInputEditor(
              label = InputEditorLabel.STYLE.label,
              options = SummarizationType.entries.map { it.label },
              defaultOption = SummarizationType.KEY_BULLET_POINT.label,
            )
          )
      ),
    genFullPrompt = { userInput, inputEditorValues ->
      val style = inputEditorValues[InputEditorLabel.STYLE.label] as String
      buildAnnotatedString {
        withStyle(GEMINI_GRADIENT_STYLE) {
          append("Lütfen aşağıdakini şu biçimde özetle: ${style.lowercase()}: ")
        }
        append(userInput)
      }
    },
    examplePrompts =
      listOf(
        "Yeni Pixel telefon, düşük ışıkta geliştirilmiş performansa ve yapay zeka destekli düzenleme araçlarına sahip gelişmiş bir kamera sistemi sunuyor. Ekran daha parlak ve daha enerji verimli. En yeni Tensor yongasıyla çalışıyor; daha hızlı işlem gücü ve gelişmiş güvenlik özellikleri sağlıyor. Pil ömrü de uzatıldı ve çoğu kullanıcı için gün boyu yetecek güç sunuyor.",
        "Bu Cuma, 24 Ocak'tan itibaren dev pandalar Bao Li ve Qing Bao, Smithsonian Ulusal Hayvanat Bahçesi ve Koruma Biyolojisi Enstitüsü'nde (NZCBI) resmen halkın ziyaretine açılıyor. 3 yaşındaki ayılar geçen Ekim ayında Washington'a geldi ve ilk çıkışlarını yapmadan önce karantina sürecinden geçti. NZCBI'nin CWCA ile yaptığı yeni anlaşma uyarınca Qing Bao ve Bao Li, yıllık 1 milyon dolar karşılığında on yıl boyunca, Nisan 2034'e kadar Amerika Birleşik Devletleri'nde kalacak. Pandalar ancak 4 ile 7 yaş arasında cinsel olgunluğa eriştiği için çift henüz üremek için çok genç.",
      ),
  ),
  CODE_SNIPPET(
    label = "Kod parçacığı",
    config =
      PromptTemplateConfig(
        inputEditors =
          listOf(
            PromptTemplateSingleSelectInputEditor(
              label = InputEditorLabel.LANGUAGE.label,
              options = LanguageType.entries.map { it.label },
              defaultOption = LanguageType.JAVASCRIPT.label,
            )
          )
      ),
    genFullPrompt = { userInput, inputEditorValues ->
      val language = inputEditorValues[InputEditorLabel.LANGUAGE.label] as String
      buildAnnotatedString {
        withStyle(GEMINI_GRADIENT_STYLE) { append("Şunu yapan bir $language kod parçacığı yaz: ") }
        append(userInput)
      }
    },
    examplePrompts =
      listOf(
        "\"Merhaba, Dünya!\" yazan bir uyarı kutusu oluştur",
        "Değeri \"AI Gallery\" olan 'appName' adında değiştirilemez bir değişken tanımla",
        "Bir for döngüsü kullanarak 1'den 5'e kadar olan sayıları yazdır.",
        "Girdi olarak verilen bir tam sayının karesini döndüren bir fonksiyon yaz.",
      ),
  ),
}
