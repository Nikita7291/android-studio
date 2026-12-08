package ru.nikita.autoexam.data

import android.content.Context
import ru.nikita.autoexam.R

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "driving_exercises")
data class DrivingExercise(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val icon: String,
    val duration: String,
    val description: String,
    val goal: String,
    val steps: List<String>,
    val mistakes: List<String>,
    val tip: String
)

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    val question: String,
    val answers: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)

@Entity(tableName = "checklist_items")
data class ChecklistItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val isChecked: Boolean = false
)

fun drivingExercises(context: Context) = listOf(
    DrivingExercise(
        id = 1,
        title = context.getString(R.string.txt_parallelnaya_parkovka),
        icon = "🅿️",
        duration = context.getString(R.string.txt_5_7_minut_na_povtorenie),
        description = context.getString(R.string.txt_trenirovka_parkovki_avtomobilya_zadnim_hod),
        goal = context.getString(R.string.txt_nauchitsya_kontrolirovat_traektoriyu_i_gab),
        steps = listOf(
            context.getString(R.string.txt_ostanovites_v_ishodnoi_pozitsii_i_ubedites),
            context.getString(R.string.txt_vklyuchite_ukazatel_povorota_esli_etogo_tr),
            context.getString(R.string.txt_kontroliruite_polozhenie_avtomobilya_po_ze),
            context.getString(R.string.txt_plavno_korrektiruite_traektoriyu_rulem_ne),
            context.getString(R.string.txt_posle_zaversheniya_manevra_ostanovites_i_z)
        ),
        mistakes = listOf(
            context.getString(R.string.txt_slishkom_vysokaya_skorost_pri_dvizhenii_za),
            context.getString(R.string.txt_kontrol_tolko_po_odnomu_zerkalu),
            context.getString(R.string.txt_rezkie_dvizheniya_rulem_i_pozdnyaya_korrek),
            context.getString(R.string.txt_nachalo_manevra_bez_otsenki_okruzhayuschei)
        ),
        tip = context.getString(R.string.txt_otrabatyvaite_uprazhnenie_medlenno_vazhnee)
    ),
    DrivingExercise(
        id = 2,
        title = context.getString(R.string.txt_zaezd_v_boks_zadnim_hodom),
        icon = context.getString(R.string.txt_icon_car),
        duration = context.getString(R.string.txt_5_7_minut_na_povtorenie),
        description = context.getString(R.string.txt_uprazhnenie_na_tochnoe_pozitsionirovanie_a),
        goal = context.getString(R.string.txt_nauchitsya_vybirat_traektoriyu_vezda_i_kon),
        steps = listOf(
            context.getString(R.string.txt_ostanovites_pered_nachalom_uprazhneniya_i),
            context.getString(R.string.txt_vyberite_ishodnoe_polozhenie_predusmotrenn),
            context.getString(R.string.txt_vklyuchite_peredachu_zadnego_hoda_i_pereme),
            context.getString(R.string.txt_pri_neobhodimosti_ostanovites_i_skorrektir),
            context.getString(R.string.txt_zavershite_vezd_bez_kontakta_s_ogranichite)
        ),
        mistakes = listOf(
            context.getString(R.string.txt_nepravilnyi_vybor_ishodnogo_polozheniya),
            context.getString(R.string.txt_popytka_vypolnit_ves_manevr_bez_promezhuto),
            context.getString(R.string.txt_ignorirovanie_slepyh_zon_i_prepyatstvii_ry),
            context.getString(R.string.txt_slishkom_pozdnyaya_ostanovka_dlya_korrekts)
        ),
        tip = context.getString(R.string.txt_pered_nachalom_dvizheniya_myslenno_predsta)
    ),
    DrivingExercise(
        id = 3,
        title = context.getString(R.string.txt_razvorot_v_ogranichennom_prostranstve),
        icon = context.getString(R.string.txt_icon_turn_back),
        duration = context.getString(R.string.txt_4_6_minut_na_povtorenie),
        description = context.getString(R.string.txt_otrabotka_razvorota_s_ispolzovaniem_dostup),
        goal = context.getString(R.string.txt_planirovat_manevr_zaranee_i_vypolnyat_neob),
        steps = listOf(
            context.getString(R.string.txt_otsenite_shirinu_dostupnogo_prostranstva_i),
            context.getString(R.string.txt_podezzhaite_k_nachalu_manevra_na_nebolshoi),
            context.getString(R.string.txt_vypolnyaite_povoroty_i_ostanovki_v_sootvet),
            context.getString(R.string.txt_pered_kazhdym_izmeneniem_napravleniya_dviz),
            context.getString(R.string.txt_posle_razvorota_vyrovnyaite_avtomobil_i_os)
        ),
        mistakes = listOf(
            context.getString(R.string.txt_nachalo_razvorota_bez_otsenki_svobodnogo_p),
            context.getString(R.string.txt_zabytye_proverki_pered_smenoi_napravleniya),
            context.getString(R.string.txt_rezkoe_otpuskanie_stsepleniya_ili_rezkoe_n),
            context.getString(R.string.txt_poterya_kontrolya_nad_bokovymi_intervalami)
        ),
        tip = context.getString(R.string.txt_razdelyaite_uprazhnenie_na_korotkie_etapy)
    ),
    DrivingExercise(
        id = 4,
        title = context.getString(R.string.txt_nachalo_dvizheniya_na_podeme),
        icon = "⛰️",
        duration = context.getString(R.string.txt_4_6_minut_na_povtorenie),
        description = context.getString(R.string.txt_trenirovka_plavnogo_nachala_dvizheniya_na),
        goal = context.getString(R.string.txt_nauchitsya_uderzhivat_avtomobil_i_nachinat),
        steps = listOf(
            context.getString(R.string.txt_ostanovite_avtomobil_na_podeme_v_meste_uka),
            context.getString(R.string.txt_zafiksiruite_avtomobil_predusmotrennym_spo),
            context.getString(R.string.txt_proverte_dorozhnuyu_obstanovku_i_ubedites),
            context.getString(R.string.txt_plavno_podgotovte_avtomobil_k_dvizheniyu_s),
            context.getString(R.string.txt_nachnite_dvizhenie_bez_rezkogo_uskoreniya)
        ),
        mistakes = listOf(
            context.getString(R.string.txt_slishkom_rannee_snyatie_fiksatsii_avtomobi),
            context.getString(R.string.txt_rezkoe_nazhatie_na_pedal_akseleratora),
            context.getString(R.string.txt_nedostatochnyi_kontrol_prostranstva_pozadi),
            context.getString(R.string.txt_speshka_pri_soglasovanii_pedalei)
        ),
        tip = context.getString(R.string.txt_tochnuyu_posledovatelnost_raboty_pedalyami)
    ),
    DrivingExercise(
        id = 5,
        title = context.getString(R.string.txt_povorot_na_90_gradusov),
        icon = context.getString(R.string.txt_icon_turn),
        duration = context.getString(R.string.txt_3_5_minut_na_povtorenie),
        description = context.getString(R.string.txt_manevrirovanie_na_povorote_s_ogranichennym),
        goal = context.getString(R.string.txt_pravilno_vybirat_skorost_i_polozhenie_avto),
        steps = listOf(
            context.getString(R.string.txt_zaranee_otsenite_napravlenie_povorota_shir),
            context.getString(R.string.txt_snizte_skorost_do_bezopasnoi_pered_nachalo),
            context.getString(R.string.txt_zaimite_korrektnoe_polozhenie_na_proezzhei),
            context.getString(R.string.txt_plavno_povernite_rulevoe_koleso_kontroliru),
            context.getString(R.string.txt_posle_povorota_vyrovnyaite_avtomobil_i_pro)
        ),
        mistakes = listOf(
            context.getString(R.string.txt_slishkom_vysokaya_skorost_pered_povorotom),
            context.getString(R.string.txt_nevernaya_otsenka_gabaritov_avtomobilya),
            context.getString(R.string.txt_rezkii_povorot_rulya),
            context.getString(R.string.txt_otsutstvie_kontrolya_za_obstanovkoi_posle)
        ),
        tip = context.getString(R.string.txt_smotrite_ne_tolko_na_kapot_no_i_na_napravl)
    )
)

fun preDriveChecklist(context: Context) = listOf(
    context.getString(R.string.txt_nastroit_polozhenie_voditelskogo_sidenya),
    context.getString(R.string.txt_nastroit_zerkala_zadnego_vida),
    context.getString(R.string.txt_proverit_chto_dveri_zakryty),
    context.getString(R.string.txt_pristegnut_remen_bezopasnosti),
    context.getString(R.string.txt_proverit_polozhenie_rychaga_korobki_pereda),
    context.getString(R.string.txt_ubeditsya_chto_avtomobil_gotov_k_nachalu_d),
    context.getString(R.string.txt_otsenit_obstanovku_vokrug_avtomobilya),
    context.getString(R.string.txt_pered_nachalom_dvizheniya_podat_signal_esl)
)

fun quizQuestions(context: Context) = listOf(
    QuizQuestion(
        question = context.getString(R.string.txt_chto_vazhno_sdelat_do_nachala_dvizheniya),
        answers = listOf(
            context.getString(R.string.txt_nastroit_sidene_i_zerkala_pristegnutsya_i),
            context.getString(R.string.txt_srazu_nazhat_na_gaz),
            context.getString(R.string.txt_vklyuchit_avariinuyu_signalizatsiyu_v_lyub)
        ),
        correctAnswerIndex = 0,
        explanation = context.getString(R.string.txt_pered_nachalom_dvizheniya_voditel_dolzhen)
    ),
    QuizQuestion(
        question = context.getString(R.string.txt_dlya_chego_voditel_ispolzuet_ukazatel_povo),
        answers = listOf(
            context.getString(R.string.txt_chtoby_poluchit_preimuschestvo_pered_drugi),
            context.getString(R.string.txt_chtoby_zaranee_soobschit_drugim_o_namereni),
            context.getString(R.string.txt_chtoby_zamenit_proverku_zerkal)
        ),
        correctAnswerIndex = 1,
        explanation = context.getString(R.string.txt_ukazatel_povorota_preduprezhdaet_drugih_uc)
    ),
    QuizQuestion(
        question = context.getString(R.string.txt_na_chto_nuzhno_obraschat_vnimanie_pri_dviz),
        answers = listOf(
            context.getString(R.string.txt_tolko_na_izobrazhenie_v_odnom_zerkale),
            context.getString(R.string.txt_tolko_na_polozhenie_rulevogo_kolesa),
            context.getString(R.string.txt_na_obstanovku_vokrug_avtomobilya_zerkala_i)
        ),
        correctAnswerIndex = 2,
        explanation = context.getString(R.string.txt_pri_dvizhenii_zadnim_hodom_vazhno_postoyan)
    ),
    QuizQuestion(
        question = context.getString(R.string.txt_chto_sleduet_sdelat_esli_vo_vremya_manevra),
        answers = listOf(
            context.getString(R.string.txt_uvelichit_skorost_chtoby_bystree_zakonchit),
            context.getString(R.string.txt_ostanovitsya_otsenit_polozhenie_avtomobily),
            context.getString(R.string.txt_prodolzhit_dvizhenie_naugad)
        ),
        correctAnswerIndex = 1,
        explanation = context.getString(R.string.txt_bezopasnaya_ostanovka_pozvolyaet_zanovo_ot)
    ),
    QuizQuestion(
        question = context.getString(R.string.txt_kak_luchshe_otrabatyvat_parkovku_zadnim_ho),
        answers = listOf(
            context.getString(R.string.txt_na_nebolshoi_skorosti_s_postoyannym_kontro),
            context.getString(R.string.txt_kak_mozhno_bystree_chtoby_sokratit_vremya),
            context.getString(R.string.txt_ne_glyadya_v_zerkala_orientiruyas_tolko_po)
        ),
        correctAnswerIndex = 0,
        explanation = context.getString(R.string.txt_nizkaya_skorost_i_postoyannyi_kontrol_pomo)
    )
)
