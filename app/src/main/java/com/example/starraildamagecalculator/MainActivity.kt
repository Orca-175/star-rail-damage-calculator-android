package com.example.starraildamagecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.starraildamagecalculator.ui.theme.StarRailDamageCalculatorTheme
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StarRailDamageCalculatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainWindow(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

class AllyStats {
    var level by mutableStateOf("80")
    var totalAtk by mutableStateOf("")
    var abilityMultiplier by mutableStateOf("")
    var critRate by mutableStateOf("5")
    var critDamage by mutableStateOf("50")
    var dmgBoost by mutableStateOf("")
    var defIgnore by mutableStateOf("")
    var resPen by mutableStateOf("")
    var trueDmgMultiplier by mutableStateOf("")
}

class EnemyStats {
    var level by mutableStateOf("95")
    var count by mutableStateOf("1")
    var defReduction by mutableStateOf("")
    var res by mutableStateOf("20")
    var dmgTaken by mutableStateOf("")
    var isBroken by mutableStateOf(false)
}

class Damage(
    private val ally: AllyStats,
    private val enemy: EnemyStats
) {
    private val defMultiplier by derivedStateOf {
        (toDoubleOrZero(ally.level) + 20) / ((toDoubleOrZero(enemy.level) + 20) *
                max(0.0, (1 - toPercentOrZero(ally.defIgnore) -
                        toPercentOrZero(enemy.defReduction))) +
                toDoubleOrZero(ally.level) + 20)
    }

    private val resMultiplier by derivedStateOf {
        1 - (toPercentOrZero(enemy.res) - toPercentOrZero(ally.resPen))
    }

    private val brokenMultiplier by derivedStateOf {
        if (enemy.isBroken) 1.0 else 0.9
    }


    val finalDamage by derivedStateOf {
        toDoubleOrZero(ally.totalAtk) * toPercentOrZero(ally.abilityMultiplier) *
                (1 + toPercentOrZero(ally.dmgBoost)) * defMultiplier * resMultiplier *
                (1 + toPercentOrZero(enemy.dmgTaken)) * brokenMultiplier *
                (1 + toPercentOrZero(ally.trueDmgMultiplier)) * toDoubleOrZero(enemy.count)
    }

    val finalCritDamage by derivedStateOf {
        finalDamage * toPercentOrZero(ally.critDamage)
    }
    val averageDamage by derivedStateOf {
        finalCritDamage * toPercentOrZero(ally.critRate) + finalDamage *
                (1 - toPercentOrZero(ally.critRate))
    }

    private fun toDoubleOrZero(value: String):  Double {
        return  value.toDoubleOrNull() ?: 0.0
    }

    private fun toPercentOrZero(value: String): Double {
        return value.toDoubleOrNull()?.div(100) ?: 0.0
    }

    // TODO: Break and Super Break Damage
}

@Composable
fun MainWindow(modifier: Modifier = Modifier) {
    val allyStats = remember { AllyStats() }
    val enemyStats = remember { EnemyStats() }
    val damage = remember { Damage(allyStats, enemyStats) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Star Rail Damage Calculator",
            fontSize = 32.sp,
            textAlign = TextAlign.Center,
            lineHeight = 32.sp,
            modifier = Modifier.padding(top = 28.dp, bottom = 20.dp)
        )
        CharacterStatsWindow(
            ally = allyStats
        )
        Spacer(
            modifier = Modifier.size(8.dp)
        )
        EnemyStatsWindow(
            enemy = enemyStats
        )
        Spacer(
            modifier = Modifier.size(8.dp)
        )
        DamageWindow(
            damage = damage
        )
        Spacer(
            modifier = Modifier.size(8.dp)
        )
    }
}

@Composable
fun StatTextField(
    stat: String,
    onStatChange: (String) -> Unit,
    @StringRes label: Int,
    modifier: Modifier = Modifier
) {
    TextField(
        value = stat,
        onValueChange = onStatChange,
        label = { Text(stringResource(label)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth().padding(bottom = 20.dp)
    )
}

@Composable
fun StatSwitch(
    checked: Boolean,
    onStatChange: (Boolean) -> Unit,
    @StringRes label: Int,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(label),
            fontSize = 18.sp
        )
        Spacer(
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onStatChange
        )
    }
}

@Composable
fun DamageRow(
    label: String,
    damage: Double,
    modifier: Modifier = Modifier
) {
    Row {
        Text(
            text = label,
            fontSize = 18.sp
        )
        Spacer(
            modifier = modifier
                .fillMaxWidth()
                .weight(weight = 1f)
        )
        Text(
            text = damage.toInt().toString(),
            fontSize = 20.sp
        )
    }
}

@Composable
fun CharacterStatsWindow(
    ally: AllyStats,
    modifier: Modifier = Modifier
) {
    Surface(
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(top = 20.dp)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Character Stats",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            StatTextField(
                stat = ally.level,
                onStatChange = {
                    if(it == "") ally.level = "" // Lets fields be blank but wont allow changes if
                    else if (it.toDoubleOrNull() != null) ally.level = it // string can't be parsed.
                },
                label = R.string.characterLevel,
            )
            StatTextField(
                stat = ally.totalAtk,
                onStatChange = {
                    if(it == "") ally.totalAtk = "" // TODO: Put lambda in fun definition instead.
                    else if (it.toDoubleOrNull() != null) ally.totalAtk = it
                },
                label = R.string.characterAtk,
            )
            StatTextField(
                stat = ally.abilityMultiplier,
                onStatChange = {
                    if(it == "") ally.abilityMultiplier = ""
                    else if (it.toDoubleOrNull() != null) ally.abilityMultiplier = it
                },
                label = R.string.characterMultiplier,
            )
            StatTextField(
                stat = ally.critRate,
                onStatChange = {
                    if(it == "") ally.critRate = ""
                    else if (it.toDoubleOrNull() != null) ally.critRate = it
                },
                label = R.string.characterCritRate,
            )
            StatTextField(
                stat = ally.critDamage,
                onStatChange = {
                    if(it == "") ally.critDamage = ""
                    else if (it.toDoubleOrNull() != null) ally.critDamage = it
                },
                label = R.string.characterCritDmg,
            )
            StatTextField(
                stat = ally.dmgBoost,
                onStatChange = {
                    if(it == "") ally.dmgBoost = ""
                    else if (it.toDoubleOrNull() != null) ally.dmgBoost = it
                },
                label = R.string.characterDmgBoost,
            )
            StatTextField(
                stat = ally.defIgnore,
                onStatChange = {
                    if(it == "") ally.defIgnore = ""
                    else if (it.toDoubleOrNull() != null) ally.defIgnore = it
                },
                label = R.string.characterDefIgnore,
            )
            StatTextField(
                stat = ally.resPen,
                onStatChange = {
                    if(it == "") ally.resPen = ""
                    else if (it.toDoubleOrNull() != null) ally.resPen = it
                },
                label = R.string.characterResPen,
            )
        }
    }
}

@Composable
fun EnemyStatsWindow(
    enemy: EnemyStats,
    modifier: Modifier = Modifier
) {
    Surface(
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(top = 20.dp)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Enemy Stats",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            StatTextField(
                stat = enemy.level,
                onStatChange = {
                    if(it == "") enemy.level = ""
                    else if (it.toDoubleOrNull() != null) enemy.level = it
                },
                label = R.string.enemyLevel,
            )
            StatTextField(
                stat = enemy.count,
                onStatChange = {
                    if(it == "") enemy.count = ""
                    else if (it.toDoubleOrNull() != null) enemy.count = it
                },
                label = R.string.enemyCount,
            )
            StatTextField(
                stat = enemy.defReduction,
                onStatChange = {
                    if(it == "") enemy.defReduction = ""
                    else if (it.toDoubleOrNull() != null) enemy.defReduction = it
                },
                label = R.string.enemyDefReduction,
            )
            StatTextField(
                stat = enemy.res,
                onStatChange = {
                    if(it == "") enemy.res = ""
                    else if (it.toDoubleOrNull() != null) enemy.res = it
                },
                label = R.string.enemyRes,
            )
            StatTextField(
                stat = enemy.dmgTaken,
                onStatChange = {
                    if(it == "") enemy.dmgTaken = ""
                    else if (it.toDoubleOrNull() != null) enemy.dmgTaken = it
                },
                label = R.string.enemyDmgTaken,
            )
            StatSwitch(
                checked = enemy.isBroken,
                onStatChange = { enemy.isBroken = it },
                label = R.string.enemyBroken,
                modifier = modifier.padding(bottom = 20.dp)
            )
        }
    }
}

@Composable
fun DamageWindow(
    damage: Damage,
    modifier: Modifier = Modifier
) {
    Surface(
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
           modifier = Modifier.padding(20.dp)
        ) {
            DamageRow(
                label = "Final Damage",
                damage = damage.finalDamage
            )
            DamageRow(
                label = "Crit Damage",
                damage = damage.finalCritDamage
            )
            DamageRow(
                label = "Average Damage",
                damage = damage.averageDamage
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Calculator() {
    StarRailDamageCalculatorTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            MainWindow(modifier = Modifier.padding(innerPadding))
        }
    }
}