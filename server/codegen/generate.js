#!/usr/bin/env node
/*
 * Генерирует JPA-классы *Impl по интерфейсам из domain/entity.
 * Запуск: node codegen/generate.js
 */
const fs = require('fs')
const path = require('path')

const root = path.resolve(__dirname, '..')
const interfacesDir = path.join(root, 'src/main/java/ru/dndmemory/domain/entity')
const extendersDir = path.join(root, 'src/main/java/ru/dndmemory/domain/extender')
const outDir = path.join(root, 'src/main/java/ru/dndmemory/domain/entity')

const entityFiles = fs.readdirSync(interfacesDir).filter((name) => name.endsWith('.java'))
const extenderFiles = fs.existsSync(extendersDir)
  ? fs.readdirSync(extendersDir).filter((name) => name.endsWith('.java'))
  : []

function reads(dir, file) {
  return fs.readFileSync(path.join(dir, file), 'utf8')
}

function normalizeSource(source) {
  let result = ''
  let depth = 0
  let inString = false
  for (let i = 0; i < source.length; i++) {
    const ch = source[i]
    if (ch === '"' && source[i - 1] !== '\\') inString = !inString
    if (!inString && ch === '(') depth++
    if (!inString && ch === ')') depth--
    if (!inString && ch === ';' && depth === 0) {
      result += ';\n'
      continue
    }
    if (!inString && ch === '@' && depth === 0 && result.trim().length > 0 && !result.endsWith('\n')) {
      result += '\n'
    }
    result += ch
  }
  return result
    .replace(/\)\s+(?=(?:[A-Za-z0-9_<>, ?.\[\]]+\s+)?(?:get|is)[A-Z])/g, ")\n")
    .replace(/\)\s+(?=@)/g, ")\n")
    .replace(/(@[A-Za-z]+)\s+(?=(?:[A-Za-z0-9_<>, ?.\[\]]+\s+)?(?:get|is)[A-Z])/g, "$1\n")
}

function parseMembers(source) {
  const members = []
  let pending = []
  for (const rawLine of normalizeSource(source).split('\n')) {
    const line = rawLine.trim()
    if (!line || line.startsWith('//') || line.startsWith('*') || line.startsWith('/*')) continue
    if (line.startsWith('@')) { pending.push(line); continue }
    const getter = line.match(/^([A-Za-z0-9_<>, ?.\[\]]+)\s+(get|is)([A-Z][A-Za-z0-9_]*)\s*\(\s*\)\s*;/)
    if (getter) {
      const name = getter[3]
      members.push({ annotations: pending, type: getter[1].trim(), name, getter: getter[2] + name, setter: 'set' + name })
    }
    pending = []
  }
  return members
}

function implType(type) {
  if (/^(UUID|String|int|long|boolean|double|float|Integer|Long|Boolean|Instant|ObjectType|ChangeOp|RetellingStatus|MemberRole|MemberStatus|LocalDate)$/.test(type)) return type
  if (type.startsWith('List<')) return type.replace(/List<([^>]+)>/, (_, inner) => `List<${implType(inner)}>`)
  return type + 'Impl'
}

function collectMembers(name, seen = new Set()) {
  if (seen.has(name)) return []
  seen.add(name)
  const dir = fs.existsSync(path.join(interfacesDir, name + '.java')) ? interfacesDir : extendersDir
  const file = path.join(dir, name + '.java')
  if (!fs.existsSync(file)) return []
  const source = fs.readFileSync(file, 'utf8')
  const parentMatch = source.match(/interface\s+\w+\s+extends\s+([^\{]+)/)
  const parents = parentMatch ? parentMatch[1].split(',').map((x) => x.trim()) : []
  const members = []
  for (const parent of parents) members.push(...collectMembers(parent, seen))
  members.push(...parseMembers(source))
  return members
}

function generate(file) {
  const source = reads(interfacesDir, file)
  if (!/@Table\s*\(/.test(source)) return
  const name = file.replace(/\.java$/, '')
  let table = (source.match(/@Table\s*\(\s*name\s*=\s*"([^"]+)"/) || [])[1]
  if (!table) {
    const constant = source.match(/TABLE_NAME\s*=\s*"([^"]+)"/)
    table = constant ? constant[1] : null
  }
  if (!table) return
  const members = collectMembers(name, new Set())
  const unique = new Map()
  for (const member of members) unique.set(member.getter, member)
  const membersFinal = [...unique.values()]
  const fields = []
  const methods = []
  for (const member of membersFinal) {
    let fieldName = member.name.charAt(0).toLowerCase() + member.name.slice(1)
    if (['default','class','interface','enum','public','private','protected','static','final','new','return','package','import','void','int','long','boolean','float','double'].includes(fieldName)) fieldName += 'Value'
    const fieldType = implType(member.type)
    const defaults = member.annotations.find((a) => a.includes('@DefaultValue'))
    let defaultValue = defaults ? (defaults.match(/@DefaultValue\("([^"]*)"\)/) || [])[1] : null
    if (defaultValue != null) {
      defaultValue = defaultValue.replace(/^\"|\"$/g, '')
      if (member.type === 'String') defaultValue = '"' + defaultValue.replace(/\\/g, '\\\\').replace(/"/g, '\\"') + '"'
    }
    const annotations = member.annotations.filter((a) => !/@Override/.test(a) && !a.includes('@DefaultValue')).map((a) => '    ' + a).join('\n')
    const initializer = defaultValue != null ? ` = ${defaultValue}` : (fieldType.startsWith('List<') ? ' = new java.util.ArrayList<>()' : '')
    fields.push(`${annotations ? annotations + '\n' : ''}    private ${fieldType} ${fieldName}${initializer};`)
    if (member.getter.startsWith('is')) {
      methods.push(`    @Override\n    public ${member.type} ${member.getter}() {\n        return ${fieldType !== member.type && member.type.startsWith('List<') ? `(${member.type}) (List<?>) ${fieldName}` : fieldName};\n    }`)
    } else {
      methods.push(`    @Override\n    public ${member.type} ${member.getter}() {\n        return ${fieldType !== member.type && member.type.startsWith('List<') ? `(${member.type}) (List<?>) ${fieldName}` : fieldName};\n    }`)
    }
    if (fieldType !== member.type) {
      methods.push(`    @Override\n    public void ${member.setter}(${member.type} value) {\n        this.${fieldName} = ${member.type.startsWith('List<') ? `(${fieldType}) (List<?>) value` : `(${fieldType}) value`};\n    }`)
    } else {
      methods.push(`    @Override\n    public void ${member.setter}(${member.type} value) {\n        this.${fieldName} = value;\n    }`)
    }
  }
  const imports = new Set([
    'javax.persistence.Access', 'javax.persistence.AccessType', 'javax.persistence.Entity', 'javax.persistence.Table',
  ])
  if (source.includes('@Id') || membersFinal.some((m) => m.annotations.some((a) => a.includes('@Id')))) imports.add('javax.persistence.Id')
  if (source.includes('@Column')) imports.add('javax.persistence.Column')
  if (source.includes('@Enumerated')) { imports.add('javax.persistence.EnumType'); imports.add('javax.persistence.Enumerated') }
  if (source.includes('@ElementCollection')) imports.add('javax.persistence.ElementCollection')
  if (source.includes('@OneToMany')) imports.add('javax.persistence.OneToMany')
  if (source.includes('@ManyToOne')) imports.add('javax.persistence.ManyToOne')
  if (source.includes('CascadeType.')) imports.add('javax.persistence.CascadeType')
  if (source.includes('FetchType.')) imports.add('javax.persistence.FetchType')
  if (source.includes('@CollectionTable')) imports.add('javax.persistence.CollectionTable')
  if (source.includes('@JoinColumn')) imports.add('javax.persistence.JoinColumn')
  if (source.includes('@OrderColumn')) imports.add('javax.persistence.OrderColumn')
  if (source.includes('@OrderBy')) imports.add('javax.persistence.OrderBy')
  if (source.includes('@FetchType')) imports.add('javax.persistence.FetchType')
  if (/@ElementCollection\(fetch = FetchType/.test(source)) imports.add('javax.persistence.FetchType')
  if (/\bUUID\b/.test(source) || membersFinal.some((m) => m.type.includes('UUID'))) imports.add('java.util.UUID')
  if (/\bInstant\b/.test(source) || membersFinal.some((m) => m.type.includes('Instant'))) imports.add('java.time.Instant')
  if (/\bList\b/.test(source) || membersFinal.some((m) => m.type.includes('List'))) imports.add('java.util.List')
  if (/\bRetellingStatus\b/.test(source) || membersFinal.some((m) => m.type === 'RetellingStatus')) imports.add('ru.dndmemory.domain.RetellingStatus')
  if (/\bMemberRole\b/.test(source) || membersFinal.some((m) => m.type === 'MemberRole')) imports.add('ru.dndmemory.domain.MemberRole')
  if (/\bObjectType\b/.test(source) || membersFinal.some((m) => m.type === 'ObjectType')) imports.add('ru.dndmemory.domain.ObjectType')
  if (/\bChangeOp\b/.test(source) || membersFinal.some((m) => m.type === 'ChangeOp')) imports.add('ru.dndmemory.domain.ChangeOp')
  if (/\bMemberStatus\b/.test(source) || membersFinal.some((m) => m.type === 'MemberStatus')) imports.add('ru.dndmemory.domain.MemberStatus')
  const body = `package ru.dndmemory.domain.entity;\n\n${[...imports].map((i) => `import ${i};`).join('\n')}\n\n@Entity(name = ${name}.ENTITY_NAME)\n@Table(name = ${name}.TABLE_NAME)\n@Access(AccessType.FIELD)\npublic class ${name}Impl implements ${name} {\n\n${fields.join('\n\n')}\n\n    public ${name}Impl() {\n    }\n\n${methods.join('\n\n')}\n}\n`
  fs.mkdirSync(outDir, { recursive: true })
  fs.writeFileSync(path.join(outDir, `${name}Impl.java`), body)
  console.log(`generated ${name}Impl`)
}

for (const file of entityFiles) generate(file)
